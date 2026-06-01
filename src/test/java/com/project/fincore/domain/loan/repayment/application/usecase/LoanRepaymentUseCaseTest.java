package com.project.fincore.domain.loan.repayment.application.usecase;

import com.project.fincore.domain.account.domain.service.AccountReader;
import com.project.fincore.domain.account.domain.entity.Account;
import com.project.fincore.domain.account.domain.entity.AccountStatus;
import com.project.fincore.domain.account.domain.entity.AccountTransaction;
import com.project.fincore.domain.account.domain.entity.TransactionReferenceType;
import com.project.fincore.domain.account.domain.entity.TransactionType;
import com.project.fincore.domain.account.domain.repository.AccountRepository;
import com.project.fincore.domain.account.domain.repository.AccountTransactionRepository;
import com.project.fincore.global.exception.BusinessException;
import com.project.fincore.global.exception.ErrorCode;
import com.project.fincore.global.idempotency.IdempotencyKeyManager;
import com.project.fincore.domain.loan.repayment.application.usecase.LoanRepaymentUseCase;
import com.project.fincore.domain.loan.execution.domain.service.LoanReader;
import com.project.fincore.domain.loan.execution.domain.entity.Loan;
import com.project.fincore.domain.loan.execution.domain.entity.LoanStatus;
import com.project.fincore.domain.loan.repayment.domain.service.RepaymentScheduleReader;
import com.project.fincore.domain.loan.repayment.presentation.dto.LoanRepaymentRequestDto;
import com.project.fincore.domain.loan.repayment.presentation.dto.LoanRepaymentResponseDto;
import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentHistory;
import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentPaymentType;
import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentSchedule;
import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentScheduleStatus;
import com.project.fincore.domain.loan.repayment.domain.repository.RepaymentHistoryRepository;
import com.project.fincore.domain.loan.repayment.domain.repository.RepaymentScheduleRepository;
import com.project.fincore.domain.loan.repayment.domain.service.RepaymentAllocationPolicy;
import com.project.fincore.domain.loan.execution.domain.repository.LoanRepository;
import com.project.fincore.global.security.FinCoreUserDetails;
import com.project.fincore.domain.user.domain.service.UserReader;
import com.project.fincore.domain.user.domain.entity.User;
import com.project.fincore.domain.user.domain.entity.UserRole;
import com.project.fincore.domain.user.domain.entity.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanRepaymentUseCaseTest {

    private LoanRepaymentUseCase loanRepaymentUseCase;

    @Mock
    private UserReader userReader;

    @Mock
    private IdempotencyKeyManager idempotencyKeyManager;

    @Mock
    private LoanReader loanReader;

    @Mock
    private RepaymentScheduleReader repaymentScheduleReader;

    @Mock
    private AccountReader accountReader;

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private RepaymentScheduleRepository repaymentScheduleRepository;

    @Mock
    private RepaymentHistoryRepository repaymentHistoryRepository;

    @Mock
    private AccountTransactionRepository accountTransactionRepository;

    @BeforeEach
    void setUp() {
        loanRepaymentUseCase = new LoanRepaymentUseCase(
                userReader,
                idempotencyKeyManager,
                loanReader,
                repaymentScheduleReader,
                accountReader,
                new RepaymentAllocationPolicy(),
                loanRepository,
                accountRepository,
                repaymentScheduleRepository,
                repaymentHistoryRepository,
                accountTransactionRepository
        );
    }

    @DisplayName("고객은 회차 상환을 처리하고 계좌 출금/상환 이력/거래 이력을 저장한다")
    @Test
    void repayInstallment() {
        FinCoreUserDetails userDetails = userDetails(1L);
        User user = user(1L);
        Account account = account(user, new BigDecimal("1000000.00"));
        Loan loan = loan(user);
        RepaymentSchedule schedule = schedule(loan);
        LoanRepaymentRequestDto request = new LoanRepaymentRequestDto(
                10L,
                100L,
                new BigDecimal("105000.00")
        );
        when(userReader.getActiveUser(userDetails)).thenReturn(user);
        when(idempotencyKeyManager.acquire("loan-repayment", 1L, "key-1")).thenReturn("redis-key");
        when(loanReader.getRepayableOwnedForUpdate(1L, user)).thenReturn(loan);
        when(repaymentScheduleReader.getPayableForUpdate(1L, 100L)).thenReturn(schedule);
        when(accountReader.getActiveOwnedForUpdate(10L, user)).thenReturn(account);
        when(repaymentHistoryRepository.save(any(RepaymentHistory.class))).thenAnswer(invocation -> {
            RepaymentHistory repaymentHistory = invocation.getArgument(0);
            ReflectionTestUtils.setField(repaymentHistory, "repaymentId", 1000L);
            return repaymentHistory;
        });
        when(accountTransactionRepository.save(any(AccountTransaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LoanRepaymentResponseDto response = loanRepaymentUseCase.repay(1L, userDetails, request, "key-1");

        assertThat(account.getBalance()).isEqualByComparingTo("895000.00");
        assertThat(schedule.getStatus()).isEqualTo(RepaymentScheduleStatus.PAID);
        assertThat(schedule.getPaidTotal()).isEqualByComparingTo("105000.00");
        assertThat(loan.getOutstandingPrincipal()).isEqualByComparingTo("900000.00");
        assertThat(response.repaymentId()).isEqualTo(1000L);
        assertThat(response.principalPaid()).isEqualByComparingTo("100000.00");
        assertThat(response.interestPaid()).isEqualByComparingTo("5000.00");
        assertThat(response.loanStatus()).isEqualTo(LoanStatus.ACTIVE);
        assertThat(response.scheduleStatus()).isEqualTo(RepaymentScheduleStatus.PAID);
        verify(idempotencyKeyManager).complete("redis-key");

        ArgumentCaptor<RepaymentHistory> historyCaptor = ArgumentCaptor.forClass(RepaymentHistory.class);
        verify(repaymentHistoryRepository).save(historyCaptor.capture());
        assertThat(historyCaptor.getValue().getPaymentType()).isEqualTo(RepaymentPaymentType.REGULAR);

        ArgumentCaptor<AccountTransaction> transactionCaptor = ArgumentCaptor.forClass(AccountTransaction.class);
        verify(accountTransactionRepository).save(transactionCaptor.capture());
        AccountTransaction transaction = transactionCaptor.getValue();
        assertThat(transaction.getTransactionType()).isEqualTo(TransactionType.LOAN_REPAYMENT);
        assertThat(transaction.getReferenceType()).isEqualTo(TransactionReferenceType.REPAYMENT_HISTORY);
        assertThat(transaction.getReferenceId()).isEqualTo(1000L);
        assertThat(transaction.getIdempotencyKey()).isEqualTo("key-1");
    }

    @DisplayName("상환 처리 중 실패하면 Redis idempotency key를 정리한다")
    @Test
    void repayReleasesIdempotencyKeyOnFailure() {
        FinCoreUserDetails userDetails = userDetails(1L);
        User user = user(1L);
        LoanRepaymentRequestDto request = new LoanRepaymentRequestDto(
                10L,
                100L,
                new BigDecimal("105000.00")
        );
        when(userReader.getActiveUser(userDetails)).thenReturn(user);
        when(idempotencyKeyManager.acquire("loan-repayment", 1L, "key-1")).thenReturn("redis-key");
        when(loanReader.getRepayableOwnedForUpdate(1L, user))
                .thenThrow(new BusinessException(ErrorCode.LOAN_NOT_FOUND));

        assertThatThrownBy(() -> loanRepaymentUseCase.repay(1L, userDetails, request, "key-1"))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.LOAN_NOT_FOUND));

        verify(idempotencyKeyManager).release("redis-key");
        verifyNoInteractions(repaymentScheduleReader, accountReader, repaymentHistoryRepository, accountTransactionRepository);
    }

    private FinCoreUserDetails userDetails(Long id) {
        return new FinCoreUserDetails(id, "user@example.com", "encoded-password", UserStatus.ACTIVE,
                List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER")));
    }

    private User user(Long id) {
        return User.builder()
                .id(id)
                .email("user" + id + "@example.com")
                .passwordHash("encoded-password")
                .name("Kim User")
                .phone("010-1234-567" + id)
                .birthDate(LocalDate.of(2000, 1, 1))
                .status(UserStatus.ACTIVE)
                .roles(Set.of(UserRole.CUSTOMER))
                .build();
    }

    private Account account(User user, BigDecimal balance) {
        return Account.builder()
                .id(10L)
                .user(user)
                .accountNumber("110-000-000001")
                .accountStatus(AccountStatus.ACTIVE)
                .balance(balance)
                .build();
    }

    private Loan loan(User user) {
        return Loan.builder()
                .loanId(1L)
                .user(user)
                .principalAmount(new BigDecimal("1000000.00"))
                .outstandingPrincipal(new BigDecimal("1000000.00"))
                .status(LoanStatus.ACTIVE)
                .build();
    }

    private RepaymentSchedule schedule(Loan loan) {
        return RepaymentSchedule.builder()
                .scheduleId(100L)
                .loan(loan)
                .installmentNo(1)
                .dueDate(LocalDate.of(2026, 6, 22))
                .principalDue(new BigDecimal("100000.00"))
                .interestDue(new BigDecimal("5000.00"))
                .lateInterestDue(BigDecimal.ZERO)
                .totalDue(new BigDecimal("105000.00"))
                .paidTotal(BigDecimal.ZERO)
                .status(RepaymentScheduleStatus.PENDING)
                .build();
    }
}
