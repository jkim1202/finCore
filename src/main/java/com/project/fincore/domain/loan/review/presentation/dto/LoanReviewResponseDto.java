package com.project.fincore.domain.loan.review.presentation.dto;

import com.project.fincore.domain.loan.applicationform.domain.entity.LoanApplicationStatus;
import com.project.fincore.domain.loan.review.domain.entity.LoanReview;
import com.project.fincore.domain.loan.review.domain.entity.LoanReviewDecision;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LoanReviewResponseDto(
        Long reviewId,
        Long applicationId,
        LoanReviewDecision decision,
        BigDecimal approvedLimit,
        BigDecimal approvedAmount,
        String rejectReason,
        LoanApplicationStatus applicationStatus,
        LocalDateTime reviewedAt
) {
    public static LoanReviewResponseDto from(LoanReview loanReview) {
        return new LoanReviewResponseDto(
                loanReview.getReviewId(),
                loanReview.getApplication().getApplication_id(),
                loanReview.getDecision(),
                loanReview.getApprovedLimit(),
                loanReview.getApprovedAmount(),
                loanReview.getRejectReason(),
                loanReview.getApplication().getStatus(),
                loanReview.getReviewedAt()
        );
    }
}
