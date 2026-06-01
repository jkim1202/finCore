package com.project.fincore.domain.loan.execution.application.usecase;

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
import com.project.fincore.domain.loan.execution.application.usecase.LoanDisbursementUseCase;
import com.project.fincore.domain.loan.applicationform.domain.service.LoanApplicationReader;
import com.project.fincore.domain.loan.applicationform.domain.entity.LoanApplication;
import com.project.fincore.domain.loan.applicationform.domain.entity.LoanApplicationStatus;
import com.project.fincore.domain.loan.execution.presentation.dto.LoanDisbursementResponseDto;
import com.project.fincore.domain.loan.execution.domain.entity.Loan;
import com.project.fincore.domain.loan.execution.domain.entity.LoanStatus;
import com.project.fincore.domain.loan.product.domain.entity.LoanProduct;
import com.project.fincore.domain.loan.execution.domain.repository.LoanRepository;
import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentSchedule;
import com.project.fincore.domain.loan.repayment.domain.repository.RepaymentScheduleRepository;
import com.project.fincore.domain.loan.repayment.domain.service.LoanInterestCalculator;
import com.project.fincore.domain.loan.repayment.domain.service.RepaymentScheduleGenerator;
import com.project.fincore.domain.loan.review.domain.service.LoanReviewReader;
import com.project.fincore.domain.loan.review.domain.entity.LoanReview;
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
class LoanDisbursementUseCaseTest {

    private LoanDisbursementUseCase loanDisbursementUseCase;

    @Mock
    private UserReader userReader;

    @Mock
    private IdempotencyKeyManager idempotencyKeyManager;

    @Mock
    private LoanApplicationReader loanApplicationReader;

    @Mock
    private LoanReviewReader loanReviewReader;

    @Mock
    private AccountReader accountReader;

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private AccountTransactionRepository accountTransactionRepository;

    @Mock
    private RepaymentScheduleRepository repaymentScheduleRepository;

    @BeforeEach
    void setUp() {
        loanDisbursementUseCase = new LoanDisbursementUseCase(
                userReader,
                idempotencyKeyManager,
                loanApplicationReader,
                loanReviewReader,
                accountReader,
                new RepaymentScheduleGenerator(new LoanInterestCalculator()),
                loanRepository,
                accountRepository,
                accountTransactionRepository,
                repaymentScheduleRepository
        );
    }

    @DisplayName("ADMIN은 승인된 대출 신청을 실행하고 계좌 입금/거래 이력/상환 스케줄을 저장한다")
    @Test
    @SuppressWarnings("unchecked")
    void disburseApprovedApplication() {
        FinCoreUserDetails adminDetails = userDetails(99L);
        User admin = user(99L, UserRole.ADMIN);
        User customer = user(1L, UserRole.CUSTOMER);
        Account account = account(customer);
        LoanApplication application = loanApplication(customer, account);
        LoanReview review = LoanReview.approve(
                application,
                new BigDecimal("30000000.00"),
                new BigDecimal("20000000.00"),
                "{}"
        );
        when(userReader.getActiveAdmin(adminDetails)).thenReturn(admin);
        when(idempotencyKeyManager.acquire("loan-disbursement", 1L, "key-1")).thenReturn("redis-key");
        when(loanApplicationReader.getApprovedForDisbursementWithLock(1L)).thenReturn(application);
        when(loanRepository.existsByApplicationId(1L)).thenReturn(false);
        when(loanReviewReader.getApprovedByApplicationId(1L)).thenReturn(review);
        when(accountReader.getActiveForUpdate(10L)).thenReturn(account);
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> {
            Loan loan = invocation.getArgument(0);
            ReflectionTestUtils.setField(loan, "loanId", 100L);
            return loan;
        });
        when(accountTransactionRepository.save(any(AccountTransaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LoanDisbursementResponseDto response = loanDisbursementUseCase.disburse(1L, adminDetails, "key-1");

        assertThat(response.loanId()).isEqualTo(100L);
        assertThat(response.applicationId()).isEqualTo(1L);
        assertThat(response.disbursedAmount()).isEqualByComparingTo("20000000.00");
        assertThat(response.loanStatus()).isEqualTo(LoanStatus.ACTIVE);
        assertThat(response.scheduleCount()).isEqualTo(24);
        assertThat(account.getBalance()).isEqualByComparingTo("20000000.00");
        verify(idempotencyKeyManager).complete("redis-key");

        ArgumentCaptor<AccountTransaction> transactionCaptor = ArgumentCaptor.forClass(AccountTransaction.class);
        verify(accountTransactionRepository).save(transactionCaptor.capture());
        AccountTransaction transaction = transactionCaptor.getValue();
        assertThat(transaction.getTransactionType()).isEqualTo(TransactionType.LOAN_DISBURSEMENT);
        assertThat(transaction.getReferenceType()).isEqualTo(TransactionReferenceType.LOAN);
        assertThat(transaction.getReferenceId()).isEqualTo(100L);
        assertThat(transaction.getIdempotencyKey()).isEqualTo("key-1");

        ArgumentCaptor<List<RepaymentSchedule>> scheduleCaptor = ArgumentCaptor.forClass(List.class);
        verify(repaymentScheduleRepository).saveAll(scheduleCaptor.capture());
        assertThat(scheduleCaptor.getValue()).hasSize(24);
    }

    @DisplayName("이미 대출이 생성된 신청은 다시 실행하지 않는다")
    @Test
    void disburseRejectsDuplicateLoan() {
        FinCoreUserDetails adminDetails = userDetails(99L);
        User admin = user(99L, UserRole.ADMIN);
        User customer = user(1L, UserRole.CUSTOMER);
        LoanApplication application = loanApplication(customer, account(customer));
        when(userReader.getActiveAdmin(adminDetails)).thenReturn(admin);
        when(idempotencyKeyManager.acquire("loan-disbursement", 1L, "key-1")).thenReturn("redis-key");
        when(loanApplicationReader.getApprovedForDisbursementWithLock(1L)).thenReturn(application);
        when(loanRepository.existsByApplicationId(1L)).thenReturn(true);

        assertThatThrownBy(() -> loanDisbursementUseCase.disburse(1L, adminDetails, "key-1"))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.LOAN_ALREADY_EXISTS));

        verify(idempotencyKeyManager).release("redis-key");
        verifyNoInteractions(loanReviewReader, accountReader, accountTransactionRepository, repaymentScheduleRepository);
    }

    private FinCoreUserDetails userDetails(Long id) {
        return new FinCoreUserDetails(id, "admin@example.com", "encoded-password", UserStatus.ACTIVE,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
    }

    private LoanApplication loanApplication(User user, Account account) {
        return LoanApplication.builder()
                .application_id(1L)
                .user(user)
                .loanProduct(loanProduct())
                .disbursementAccount(account)
                .requestedAmount(new BigDecimal("20000000.00"))
                .requestedTermMonths(24)
                .annualIncome(new BigDecimal("60000000.00"))
                .existingDebtAmount(BigDecimal.ZERO)
                .status(LoanApplicationStatus.APPROVED)
                .build();
    }

    private User user(Long id, UserRole role) {
        return User.builder()
                .id(id)
                .email("user" + id + "@example.com")
                .passwordHash("encoded-password")
                .name("Kim User")
                .phone("010-1234-567" + id)
                .birthDate(LocalDate.of(2000, 1, 1))
                .status(UserStatus.ACTIVE)
                .roles(Set.of(role))
                .build();
    }

    private Account account(User user) {
        return Account.builder()
                .id(10L)
                .user(user)
                .accountNumber("110-000-000001")
                .accountStatus(AccountStatus.ACTIVE)
                .balance(BigDecimal.ZERO)
                .build();
    }

    private LoanProduct loanProduct() {
        return LoanProduct.builder()
                .loanProductId(1L)
                .productName("Standard Credit Loan")
                .minAmount(new BigDecimal("1000000.00"))
                .maxAmount(new BigDecimal("50000000.00"))
                .baseInterestRate(new BigDecimal("5.20"))
                .overdueInterestRate(new BigDecimal("8.20"))
                .minTermMonths(6)
                .maxTermMonths(36)
                .active(true)
                .build();
    }
}
