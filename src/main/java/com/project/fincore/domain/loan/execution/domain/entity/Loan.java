package com.project.fincore.domain.loan.execution.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import com.project.fincore.domain.account.domain.entity.Account;
import com.project.fincore.domain.loan.applicationform.domain.entity.LoanApplication;
import com.project.fincore.domain.loan.product.domain.entity.LoanProduct;
import com.project.fincore.domain.loan.review.domain.entity.LoanReview;
import com.project.fincore.global.exception.BusinessException;
import com.project.fincore.global.exception.ErrorCode;
import com.project.fincore.domain.user.domain.entity.User;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "loan")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Builder
@ToString
@EntityListeners(AuditingEntityListener.class)
public class Loan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "loan_id")
    private Long loanId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false, unique = true)
    private LoanApplication application;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_product_id", nullable = false)
    private LoanProduct loanProduct;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disbursement_account_id", nullable = false)
    private Account disbursementAccount;

    @Column(name = "principal_amount", nullable = false)
    private BigDecimal principalAmount;

    @Column(name = "outstanding_principal", nullable = false)
    private BigDecimal outstandingPrincipal;

    @Column(name = "interest_rate", nullable = false)
    private BigDecimal interestRate;

    @Column(name = "overdue_interest_rate", nullable = false)
    private BigDecimal overdueInterestRate;

    @Column(name = "term_months", nullable = false)
    private Integer termMonths;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private LoanStatus status;

    @Column(name = "disbursed_at")
    private LocalDateTime disbursedAt;

    @Column(name = "maturity_date")
    private LocalDate maturityDate;

    @CreatedDate
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public static Loan createPending(LoanApplication application, LoanReview review) {
        if (review.getApprovedAmount() == null || review.getApprovedAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ErrorCode.LOAN_INVALID_DISBURSEMENT_AMOUNT);
        }

        return Loan.builder()
                .application(application)
                .user(application.getUser())
                .loanProduct(application.getLoanProduct())
                .disbursementAccount(application.getDisbursementAccount())
                .principalAmount(review.getApprovedAmount())
                .outstandingPrincipal(review.getApprovedAmount())
                .interestRate(application.getLoanProduct().getBaseInterestRate())
                .overdueInterestRate(application.getLoanProduct().getOverdueInterestRate())
                .termMonths(application.getRequestedTermMonths())
                .status(LoanStatus.PENDING_DISBURSEMENT)
                .build();
    }

    public void disburse() {
        if (!LoanStatus.PENDING_DISBURSEMENT.equals(status)) {
            throw new BusinessException(ErrorCode.LOAN_INVALID_STATUS);
        }

        LocalDateTime now = LocalDateTime.now();
        this.status = LoanStatus.ACTIVE;
        this.disbursedAt = now;
        this.maturityDate = now.toLocalDate().plusMonths(termMonths);
    }

    public void repayPrincipal(BigDecimal principalPaid) {
        validateRepayable();
        if (principalPaid == null || principalPaid.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(ErrorCode.REPAYMENT_INVALID_AMOUNT);
        }
        if (principalPaid.compareTo(outstandingPrincipal) > 0) {
            throw new BusinessException(ErrorCode.REPAYMENT_INVALID_AMOUNT);
        }

        this.outstandingPrincipal = this.outstandingPrincipal.subtract(principalPaid);
        if (this.outstandingPrincipal.compareTo(BigDecimal.ZERO) == 0) {
            this.status = LoanStatus.PAID_OFF;
        }
    }

    public void validateRepayable() {
        if (!LoanStatus.ACTIVE.equals(status) && !LoanStatus.OVERDUE.equals(status)) {
            throw new BusinessException(ErrorCode.LOAN_INVALID_STATUS);
        }
    }

    public void markOverdueIfNeeded() {
        if (LoanStatus.ACTIVE.equals(status)) {
            this.status = LoanStatus.OVERDUE;
        }
    }
}
