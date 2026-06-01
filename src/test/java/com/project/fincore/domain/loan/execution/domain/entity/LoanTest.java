package com.project.fincore.domain.loan.execution.domain.entity;

import com.project.fincore.domain.account.domain.entity.Account;
import com.project.fincore.domain.account.domain.entity.AccountStatus;
import com.project.fincore.global.exception.BusinessException;
import com.project.fincore.global.exception.ErrorCode;
import com.project.fincore.domain.loan.execution.domain.entity.Loan;
import com.project.fincore.domain.loan.applicationform.domain.entity.LoanApplication;
import com.project.fincore.domain.loan.applicationform.domain.entity.LoanApplicationStatus;
import com.project.fincore.domain.loan.execution.domain.entity.LoanStatus;
import com.project.fincore.domain.loan.product.domain.entity.LoanProduct;
import com.project.fincore.domain.loan.review.domain.entity.LoanReview;
import com.project.fincore.domain.user.domain.entity.User;
import com.project.fincore.domain.user.domain.entity.UserRole;
import com.project.fincore.domain.user.domain.entity.UserStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LoanTest {

    @DisplayName("승인 심사 결과로 실행 대기 상태의 대출을 생성한다")
    @Test
    void createPendingCreatesLoanFromApprovedReview() {
        LoanApplication application = loanApplication();
        LoanReview review = LoanReview.approve(
                application,
                new BigDecimal("30000000.00"),
                new BigDecimal("20000000.00"),
                "{}"
        );

        Loan loan = Loan.createPending(application, review);

        assertThat(loan.getApplication()).isEqualTo(application);
        assertThat(loan.getPrincipalAmount()).isEqualByComparingTo("20000000.00");
        assertThat(loan.getOutstandingPrincipal()).isEqualByComparingTo("20000000.00");
        assertThat(loan.getInterestRate()).isEqualByComparingTo("5.20");
        assertThat(loan.getOverdueInterestRate()).isEqualByComparingTo("8.20");
        assertThat(loan.getTermMonths()).isEqualTo(24);
        assertThat(loan.getStatus()).isEqualTo(LoanStatus.PENDING_DISBURSEMENT);
    }

    @DisplayName("실행 대기 상태의 대출을 실행하면 ACTIVE 상태와 실행일/만기일이 설정된다")
    @Test
    void disburseActivatesLoan() {
        Loan loan = Loan.createPending(
                loanApplication(),
                LoanReview.approve(loanApplication(), new BigDecimal("30000000.00"), new BigDecimal("20000000.00"), "{}")
        );

        loan.disburse();

        assertThat(loan.getStatus()).isEqualTo(LoanStatus.ACTIVE);
        assertThat(loan.getDisbursedAt()).isNotNull();
        assertThat(loan.getMaturityDate()).isEqualTo(loan.getDisbursedAt().toLocalDate().plusMonths(24));
    }

    @DisplayName("실행 대기 상태가 아닌 대출은 실행할 수 없다")
    @Test
    void disburseRejectsInvalidStatus() {
        Loan loan = Loan.builder()
                .status(LoanStatus.ACTIVE)
                .termMonths(24)
                .build();

        assertThatThrownBy(loan::disburse)
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.LOAN_INVALID_STATUS));
    }

    @DisplayName("상환 원금만큼 대출 잔액을 감소시킨다")
    @Test
    void repayPrincipalDecreasesOutstandingPrincipal() {
        Loan loan = Loan.builder()
                .status(LoanStatus.ACTIVE)
                .principalAmount(new BigDecimal("1000000.00"))
                .outstandingPrincipal(new BigDecimal("1000000.00"))
                .build();

        loan.repayPrincipal(new BigDecimal("300000.00"));

        assertThat(loan.getOutstandingPrincipal()).isEqualByComparingTo("700000.00");
        assertThat(loan.getStatus()).isEqualTo(LoanStatus.ACTIVE);
    }

    @DisplayName("잔여 원금을 모두 상환하면 대출을 완납 상태로 변경한다")
    @Test
    void repayPrincipalPaysOffLoan() {
        Loan loan = Loan.builder()
                .status(LoanStatus.ACTIVE)
                .principalAmount(new BigDecimal("1000000.00"))
                .outstandingPrincipal(new BigDecimal("1000000.00"))
                .build();

        loan.repayPrincipal(new BigDecimal("1000000.00"));

        assertThat(loan.getOutstandingPrincipal()).isEqualByComparingTo("0.00");
        assertThat(loan.getStatus()).isEqualTo(LoanStatus.PAID_OFF);
    }

    @DisplayName("활성 대출은 연체 필요 시 OVERDUE 상태로 변경된다")
    @Test
    void markOverdueIfNeededUpdatesActiveLoan() {
        Loan loan = Loan.builder()
                .status(LoanStatus.ACTIVE)
                .build();

        loan.markOverdueIfNeeded();

        assertThat(loan.getStatus()).isEqualTo(LoanStatus.OVERDUE);
    }

    @DisplayName("완납 대출은 연체 처리해도 상태를 변경하지 않는다")
    @Test
    void markOverdueIfNeededDoesNotUpdatePaidOffLoan() {
        Loan loan = Loan.builder()
                .status(LoanStatus.PAID_OFF)
                .build();

        loan.markOverdueIfNeeded();

        assertThat(loan.getStatus()).isEqualTo(LoanStatus.PAID_OFF);
    }

    private LoanApplication loanApplication() {
        User user = User.builder()
                .id(1L)
                .email("user@example.com")
                .passwordHash("encoded-password")
                .name("Kim User")
                .phone("010-1234-5678")
                .birthDate(LocalDate.of(2000, 1, 1))
                .status(UserStatus.ACTIVE)
                .roles(Set.of(UserRole.CUSTOMER))
                .build();

        LoanProduct loanProduct = LoanProduct.builder()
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

        Account account = Account.builder()
                .id(10L)
                .user(user)
                .accountNumber("110-000-000001")
                .accountStatus(AccountStatus.ACTIVE)
                .balance(BigDecimal.ZERO)
                .build();

        return LoanApplication.builder()
                .application_id(1L)
                .user(user)
                .loanProduct(loanProduct)
                .disbursementAccount(account)
                .requestedAmount(new BigDecimal("20000000.00"))
                .requestedTermMonths(24)
                .annualIncome(new BigDecimal("60000000.00"))
                .existingDebtAmount(BigDecimal.ZERO)
                .status(LoanApplicationStatus.APPROVED)
                .build();
    }
}
