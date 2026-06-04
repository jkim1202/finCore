package com.project.fincore.global.idempotency;

import lombok.RequiredArgsConstructor;
import com.project.fincore.global.exception.BusinessException;
import com.project.fincore.global.exception.ErrorCode;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;

import java.time.Duration;

@Component
@RequiredArgsConstructor
public class IdempotencyKeyManager {
    private static final Duration DEFAULT_TTL = Duration.ofMinutes(10);

    private final StringRedisTemplate stringRedisTemplate;

    public void acquire(
            String namespace,
            Long resourceId,
            String idempotencyKey
    ) {
        if (!StringUtils.hasText(idempotencyKey)) {
            return;
        }

        validateRequiredArguments(namespace, resourceId);

        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            throw new IllegalStateException(
                    "IdempotencyKeyManager.acquire must be called within an active transaction."
            );
        }

        String redisKey = generateKey(namespace, resourceId, idempotencyKey);

        Boolean acquired = stringRedisTemplate.opsForValue()
                .setIfAbsent(redisKey, "PROCESSING", DEFAULT_TTL);

        if (!Boolean.TRUE.equals(acquired)) {
            throw new BusinessException(ErrorCode.COMMON_DUPLICATE_REQUEST);
        }

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCommit() {
                        complete(redisKey);
                    }

                    @Override
                    public void afterCompletion(int status) {
                        if (status != STATUS_COMMITTED) {
                            release(redisKey);
                        }
                    }
                }
        );
    }

    private void validateRequiredArguments(String namespace, Long resourceId) {
        if (!StringUtils.hasText(namespace)) {
            throw new IllegalArgumentException("namespace must not be blank");
        }

        if (resourceId == null) {
            throw new IllegalArgumentException("resourceId must not be null");
        }
    }

    private String generateKey(String namespace, Long resourceId, String idempotencyKey) {
        return namespace + ":" + resourceId + ":" + idempotencyKey;
    }

    public void release(String redisKey) {
        if (StringUtils.hasText(redisKey)) {
            stringRedisTemplate.delete(redisKey);
        }
    }

    public void complete(String redisKey) {
        if (StringUtils.hasText(redisKey)) {
            stringRedisTemplate.opsForValue().set(redisKey, "COMPLETED", DEFAULT_TTL);
        }
    }
}
