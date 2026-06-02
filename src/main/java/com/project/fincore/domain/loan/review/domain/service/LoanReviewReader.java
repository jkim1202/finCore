package com.project.fincore.domain.loan.review.domain.service;

import lombok.RequiredArgsConstructor;
import com.project.fincore.global.exception.BusinessException;
import com.project.fincore.global.exception.ErrorCode;
import com.project.fincore.domain.loan.review.domain.entity.LoanReview;
import com.project.fincore.domain.loan.review.domain.entity.LoanReviewDecision;
import com.project.fincore.domain.loan.review.domain.repository.LoanReviewRepository;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LoanReviewReader {
    private final LoanReviewRepository loanReviewRepository;

    public LoanReview getApprovedByApplicationId(Long applicationId) {
        LoanReview loanReview = loanReviewRepository.findByApplicationId(applicationId)
                .orElseThrow(() -> new BusinessException(ErrorCode.LOAN_REVIEW_NOT_FOUND));

        if (!LoanReviewDecision.APPROVED.equals(loanReview.getDecision()) || loanReview.getApprovedAmount() == null) {
            throw new BusinessException(ErrorCode.LOAN_REVIEW_NOT_APPROVED);
        }

        return loanReview;
    }
}
