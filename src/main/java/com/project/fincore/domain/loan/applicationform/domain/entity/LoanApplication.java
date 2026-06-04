package com.project.fincore.domain.loan.applicationform.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import com.project.fincore.domain.account.domain.entity.Account;
import com.project.fincore.domain.loan.product.domain.entity.LoanProduct;
import com.project.fincore.global.exception.BusinessException;
import com.project.fincore.global.exception.ErrorCode;
import com.project.fincore.domain.user.domain.entity.User;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "loan_application")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Builder
@EntityListeners(AuditingEntityListener.class)
public class LoanApplication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long applicationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_product_id", nullable = false)
    private LoanProduct loanProduct;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disbursement_account_id", nullable = false)
    private Account disbursementAccount;

    @Column(name = "requested_amount", nullable = false)
    private BigDecimal requestedAmount;

    @Column(name = "requested_term_months", nullable = false)
    private Integer requestedTermMonths;

    @Column(name = "annual_income", nullable = false)
    private BigDecimal annualIncome;

    @Column(name = "existing_debt_amount", nullable = false)
    private BigDecimal existingDebtAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private LoanApplicationStatus status;

    @CreatedDate
    @Column(name = "submitted_at", nullable = false)
    private LocalDateTime submittedAt;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    public static LoanApplication submit(
            User user,
            LoanProduct loanProduct,
            Account disbursementAccount,
            BigDecimal requestedAmount,
            Integer requestedTermMonths,
            BigDecimal annualIncome,
            BigDecimal existingDebtAmount
    ) {
        validateRequestedAmount(loanProduct, requestedAmount);
        validateRequestedTerm(loanProduct, requestedTermMonths);

        return LoanApplication.builder()
                .user(user)
                .loanProduct(loanProduct)
                .disbursementAccount(disbursementAccount)
                .requestedAmount(requestedAmount)
                .requestedTermMonths(requestedTermMonths)
                .annualIncome(annualIncome)
                .existingDebtAmount(existingDebtAmount == null ? BigDecimal.ZERO : existingDebtAmount)
                .status(LoanApplicationStatus.SUBMITTED)
                .build();
    }

    public void approveReview() {
        validateReviewable();
        this.status = status.transitionTo(LoanApplicationStatus.APPROVED);
        this.reviewedAt = LocalDateTime.now();
    }

    public void rejectReview() {
        validateReviewable();
        this.status = status.transitionTo(LoanApplicationStatus.REJECTED);
        this.reviewedAt = LocalDateTime.now();
    }

    public void validateReviewable() {
        if (status == null || !status.isReviewable()) {
            throw new BusinessException(ErrorCode.LOAN_APPLICATION_INVALID_STATUS);
        }
    }

    private static void validateRequestedTerm(LoanProduct loanProduct, Integer requestedTermMonths) {
        if(loanProduct.getMinTermMonths() > requestedTermMonths || loanProduct.getMaxTermMonths() < requestedTermMonths) {
            throw new BusinessException(ErrorCode.LOAN_PRODUCT_INVALID_LOAN_TERM_MONTHS);
        }
    }

    private static void validateRequestedAmount(LoanProduct loanProduct, BigDecimal requestedAmount) {
        if(requestedAmount.compareTo(loanProduct.getMinAmount()) < 0 || requestedAmount.compareTo(loanProduct.getMaxAmount()) > 0){
            throw new BusinessException(ErrorCode.LOAN_PRODUCT_INVALID_LOAN_AMOUNT);
        }
    }
}
