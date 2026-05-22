package org.example.fincore.loan.repayment.usecase;

import org.example.fincore.account.component.AccountReader;
import org.example.fincore.account.entity.Account;
import org.example.fincore.account.entity.AccountStatus;
import org.example.fincore.account.entity.AccountTransaction;
import org.example.fincore.account.entity.TransactionReferenceType;
import org.example.fincore.account.entity.TransactionType;
import org.example.fincore.account.repository.AccountRepository;
import org.example.fincore.account.repository.AccountTransactionRepository;
import org.example.fincore.common.exception.BusinessException;
import org.example.fincore.common.exception.ErrorCode;
import org.example.fincore.common.idempotency.IdempotencyKeyManager;
import org.example.fincore.loan.component.LoanReader;
import org.example.fincore.loan.entity.Loan;
import org.example.fincore.loan.entity.LoanStatus;
import org.example.fincore.loan.repayment.component.RepaymentScheduleReader;
import org.example.fincore.loan.repayment.dto.LoanRepaymentRequestDto;
import org.example.fincore.loan.repayment.dto.LoanRepaymentResponseDto;
import org.example.fincore.loan.repayment.entity.RepaymentHistory;
import org.example.fincore.loan.repayment.entity.RepaymentPaymentType;
import org.example.fincore.loan.repayment.entity.RepaymentSchedule;
import org.example.fincore.loan.repayment.entity.RepaymentScheduleStatus;
import org.example.fincore.loan.repayment.repository.RepaymentHistoryRepository;
import org.example.fincore.loan.repayment.repository.RepaymentScheduleRepository;
import org.example.fincore.loan.repayment.service.RepaymentAllocationPolicy;
import org.example.fincore.loan.repository.LoanRepository;
import org.example.fincore.security.FinCoreUserDetails;
import org.example.fincore.user.component.UserReader;
import org.example.fincore.user.entity.User;
import org.example.fincore.user.entity.UserRole;
import org.example.fincore.user.entity.UserStatus;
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
