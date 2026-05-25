package org.example.fincore.loan.application.component;

import lombok.RequiredArgsConstructor;
import org.example.fincore.common.exception.BusinessException;
import org.example.fincore.common.exception.ErrorCode;
import org.example.fincore.loan.application.entity.LoanApplicationStatus;
import org.example.fincore.loan.application.repository.LoanApplicationRepository;
import org.example.fincore.loan.entity.LoanStatus;
import org.example.fincore.loan.repository.LoanRepository;
import org.example.fincore.user.entity.User;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class LoanApplicationEligibilityChecker {
    private static final List<LoanApplicationStatus> IN_PROGRESS_APPLICATION_STATUSES = List.of(
            LoanApplicationStatus.SUBMITTED,
            LoanApplicationStatus.UNDER_REVIEW,
            LoanApplicationStatus.APPROVED
    );
    private static final List<LoanStatus> IN_PROGRESS_LOAN_STATUSES = List.of(
            LoanStatus.PENDING_DISBURSEMENT,
            LoanStatus.ACTIVE,
            LoanStatus.OVERDUE
    );

    private final LoanApplicationRepository loanApplicationRepository;
    private final LoanRepository loanRepository;

    public void validateCanApply(User user) {
        if (loanApplicationRepository.existsByUserAndStatusIn(user, IN_PROGRESS_APPLICATION_STATUSES)) {
            throw new BusinessException(ErrorCode.LOAN_APPLICATION_ALREADY_IN_PROGRESS);
        }
        if (loanRepository.existsByUserAndStatusIn(user, IN_PROGRESS_LOAN_STATUSES)) {
            throw new BusinessException(ErrorCode.LOAN_ALREADY_IN_PROGRESS);
        }
    }
}
