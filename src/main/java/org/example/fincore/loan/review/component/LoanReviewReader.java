package org.example.fincore.loan.review.component;

import lombok.RequiredArgsConstructor;
import org.example.fincore.common.exception.BusinessException;
import org.example.fincore.common.exception.ErrorCode;
import org.example.fincore.loan.review.entity.LoanReview;
import org.example.fincore.loan.review.entity.LoanReviewDecision;
import org.example.fincore.loan.review.repository.LoanReviewRepository;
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
