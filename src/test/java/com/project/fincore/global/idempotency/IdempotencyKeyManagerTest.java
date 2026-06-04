package com.project.fincore.global.idempotency;

import com.project.fincore.global.exception.BusinessException;
import com.project.fincore.global.exception.ErrorCode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IdempotencyKeyManagerTest {
    private static final Duration DEFAULT_TTL = Duration.ofMinutes(10);
    private static final String REDIS_KEY = "loan-execution:1:key-1";

    private IdempotencyKeyManager idempotencyKeyManager;

    @Mock
    private StringRedisTemplate stringRedisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @BeforeEach
    void setUp() {
        idempotencyKeyManager = new IdempotencyKeyManager(stringRedisTemplate);
    }

    @AfterEach
    void tearDown() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @DisplayName("idempotency key가 없으면 Redis를 사용하지 않는다")
    @Test
    void acquireSkipsBlankIdempotencyKey() {
        idempotencyKeyManager.acquire("loan-execution", 1L, " ");

        verifyNoInteractions(stringRedisTemplate);
    }

    @DisplayName("idempotency key는 활성 트랜잭션 안에서만 획득할 수 있다")
    @Test
    void acquireRequiresActiveTransaction() {
        assertThatThrownBy(() -> idempotencyKeyManager.acquire("loan-execution", 1L, "key-1"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("IdempotencyKeyManager.acquire must be called within an active transaction.");
    }

    @DisplayName("namespace가 비어 있으면 내부 호출 계약 위반 예외를 던진다")
    @Test
    void acquireRejectsBlankNamespace() {
        assertThatThrownBy(() -> idempotencyKeyManager.acquire(" ", 1L, "key-1"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("namespace must not be blank");
    }

    @DisplayName("resourceId가 없으면 내부 호출 계약 위반 예외를 던진다")
    @Test
    void acquireRejectsNullResourceId() {
        assertThatThrownBy(() -> idempotencyKeyManager.acquire("loan-execution", null, "key-1"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("resourceId must not be null");
    }

    @DisplayName("이미 처리 중인 key면 중복 요청 예외를 던진다")
    @Test
    void acquireRejectsDuplicateRequest() {
        TransactionSynchronizationManager.initSynchronization();
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(REDIS_KEY, "PROCESSING", DEFAULT_TTL)).thenReturn(false);

        assertThatThrownBy(() -> idempotencyKeyManager.acquire("loan-execution", 1L, "key-1"))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.COMMON_DUPLICATE_REQUEST));
    }

    @DisplayName("트랜잭션 커밋 후 key를 완료 상태로 변경한다")
    @Test
    void acquireCompletesKeyAfterCommit() {
        TransactionSynchronizationManager.initSynchronization();
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(REDIS_KEY, "PROCESSING", DEFAULT_TTL)).thenReturn(true);

        idempotencyKeyManager.acquire("loan-execution", 1L, "key-1");

        List<TransactionSynchronization> synchronizations =
                TransactionSynchronizationManager.getSynchronizations();
        synchronizations.forEach(TransactionSynchronization::afterCommit);
        synchronizations.forEach(synchronization ->
                synchronization.afterCompletion(TransactionSynchronization.STATUS_COMMITTED));

        verify(valueOperations).set(REDIS_KEY, "COMPLETED", DEFAULT_TTL);
        verify(stringRedisTemplate, never()).delete(REDIS_KEY);
    }

    @DisplayName("트랜잭션이 롤백되면 key를 해제한다")
    @Test
    void acquireReleasesKeyAfterRollback() {
        TransactionSynchronizationManager.initSynchronization();
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(REDIS_KEY, "PROCESSING", DEFAULT_TTL)).thenReturn(true);

        idempotencyKeyManager.acquire("loan-execution", 1L, "key-1");

        TransactionSynchronizationManager.getSynchronizations()
                .forEach(synchronization ->
                        synchronization.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));

        verify(stringRedisTemplate).delete(REDIS_KEY);
        verify(valueOperations, never()).set(REDIS_KEY, "COMPLETED", DEFAULT_TTL);
    }
}
