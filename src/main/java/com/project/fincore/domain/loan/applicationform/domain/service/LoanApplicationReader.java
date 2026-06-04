package com.project.fincore.domain.loan.applicationform.domain.service;

import lombok.RequiredArgsConstructor;
import com.project.fincore.global.exception.BusinessException;
import com.project.fincore.global.exception.ErrorCode;
import com.project.fincore.domain.loan.applicationform.domain.entity.LoanApplication;
import com.project.fincore.domain.loan.applicationform.domain.entity.LoanApplicationStatus;
import com.project.fincore.domain.loan.applicationform.domain.repository.LoanApplicationRepository;
import com.project.fincore.domain.user.domain.entity.User;
import com.project.fincore.domain.user.domain.entity.UserRole;
import org.springframework.stereotype.Component;

// 서비스로 보는게 맞음.
@Component
@RequiredArgsConstructor
// 도메인 서비스가 아니라 애플리케이션의 유스케이스에서 처리해야 하는 로직도 포함되어있음.
public class LoanApplicationReader { // -> LoanApplicationService
    private final LoanApplicationRepository loanApplicationRepository;

    public LoanApplication getById(Long applicationId) {
        return loanApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new BusinessException(ErrorCode.LOAN_APPLICATION_NOT_FOUND));
    }

    public LoanApplication getReadableBy(Long applicationId, User user) {
        LoanApplication loanApplication = getById(applicationId);
        validateReadableBy(loanApplication, user);
        return loanApplication;
    }

    public LoanApplication getSubmittedForReview(Long applicationId) {
        LoanApplication loanApplication = getById(applicationId);
        loanApplication.validateReviewable();
        return loanApplication;
    }

    public LoanApplication getApprovedForDisbursementWithLock(Long applicationId) {
        LoanApplication loanApplication = loanApplicationRepository.findByIdForUpdateWithDetails(applicationId)
                .orElseThrow(() -> new BusinessException(ErrorCode.LOAN_APPLICATION_NOT_FOUND));

        if (!LoanApplicationStatus.APPROVED.equals(loanApplication.getStatus())) {
            throw new BusinessException(ErrorCode.LOAN_APPLICATION_INVALID_STATUS);
        }

        return loanApplication;
    }

    private void validateReadableBy(LoanApplication loanApplication, User user) {
        boolean owner = loanApplication.getUser().getId().equals(user.getId());
        // UserRole.ADMIN 권한을 여기서 조회하는 건 맞지 않음.
        boolean admin = user.getRoles().contains(UserRole.ADMIN);

        if (!owner && !admin) {
            throw new BusinessException(ErrorCode.LOAN_APPLICATION_ACCESS_DENIED);
        }
    }
}
