package com.project.fincore.domain.loan.applicationform.domain.entity;

import com.project.fincore.global.exception.BusinessException;
import com.project.fincore.global.exception.ErrorCode;

public enum LoanApplicationStatus {
    SUBMITTED, UNDER_REVIEW, APPROVED, REJECTED, CANCELLED;

    public boolean canTransitionTo(LoanApplicationStatus nextStatus) {
        return switch (this) {
            case SUBMITTED -> nextStatus == UNDER_REVIEW
                    || nextStatus == APPROVED
                    || nextStatus == REJECTED
                    || nextStatus == CANCELLED;
            case UNDER_REVIEW -> nextStatus == APPROVED
                    || nextStatus == REJECTED
                    || nextStatus == CANCELLED;
            case APPROVED, REJECTED, CANCELLED -> false;
        };
    }

    public LoanApplicationStatus transitionTo(LoanApplicationStatus nextStatus) {
        if (!canTransitionTo(nextStatus)) {
            throw new BusinessException(ErrorCode.LOAN_APPLICATION_INVALID_STATUS);
        }

        return nextStatus;
    }

    public boolean isReviewable() {
        return this == SUBMITTED || this == UNDER_REVIEW;
    }
}
