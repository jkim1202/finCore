package com.project.fincore.domain.loan.review.application.usecase;

import lombok.RequiredArgsConstructor;
import com.project.fincore.global.exception.BusinessException;
import com.project.fincore.global.exception.ErrorCode;
import com.project.fincore.domain.loan.applicationform.domain.service.LoanApplicationReader;
import com.project.fincore.domain.loan.applicationform.domain.entity.LoanApplication;
import com.project.fincore.domain.loan.review.presentation.dto.LoanReviewResponseDto;
import com.project.fincore.domain.loan.review.domain.entity.LoanReview;
import com.project.fincore.domain.loan.review.domain.model.LoanReviewEvaluation;
import com.project.fincore.domain.loan.review.domain.repository.LoanReviewRepository;
import com.project.fincore.domain.loan.review.domain.service.LoanReviewDecisionPolicy;
import com.project.fincore.domain.loan.review.domain.service.LoanReviewRuleSnapshotWriter;
import com.project.fincore.global.security.FinCoreUserDetails;
import com.project.fincore.domain.user.domain.service.UserReader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LoanApplicationReviewUseCase {
    private final UserReader userReader;
    private final LoanApplicationReader loanApplicationReader;
    private final LoanReviewDecisionPolicy loanReviewDecisionPolicy;
    private final LoanReviewRuleSnapshotWriter loanReviewRuleSnapshotWriter;
    private final LoanReviewRepository loanReviewRepository;

    @Transactional
    public LoanReviewResponseDto reviewLoanApplication(Long applicationId, FinCoreUserDetails userDetails) {
        userReader.getActiveAdmin(userDetails);

        if (loanReviewRepository.existsByApplicationId(applicationId)) {
            throw new BusinessException(ErrorCode.LOAN_REVIEW_ALREADY_EXISTS);
        }

        LoanApplication application = loanApplicationReader.getSubmittedForReview(applicationId);
        LoanReviewEvaluation evaluation = loanReviewDecisionPolicy.evaluate(application);
        String ruleSnapshot = loanReviewRuleSnapshotWriter.write(evaluation);

        LoanReview loanReview;
        if (evaluation.approved()) {
            application.approveReview();
            loanReview = LoanReview.approve(
                    application,
                    evaluation.approvedLimit(),
                    evaluation.approvedAmount(),
                    ruleSnapshot
            );
        } else {
            application.rejectReview();
            loanReview = LoanReview.reject(
                    application,
                    evaluation.approvedLimit(),
                    evaluation.rejectReason(),
                    ruleSnapshot
            );
        }

        return LoanReviewResponseDto.from(loanReviewRepository.save(loanReview));
    }
}
