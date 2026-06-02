package com.project.fincore.domain.loan.execution.domain.service;

import lombok.RequiredArgsConstructor;
import com.project.fincore.global.exception.BusinessException;
import com.project.fincore.global.exception.ErrorCode;
import com.project.fincore.domain.loan.execution.domain.entity.Loan;
import com.project.fincore.domain.loan.execution.domain.repository.LoanRepository;
import com.project.fincore.domain.user.domain.entity.User;
import com.project.fincore.domain.user.domain.entity.UserRole;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LoanReader {
    private final LoanRepository loanRepository;

    public Loan getReadableBy(Long loanId, User user) {
        Loan loan = loanRepository.findByIdWithUser(loanId)
                .orElseThrow(() -> new BusinessException(ErrorCode.LOAN_NOT_FOUND));

        validateReadableBy(loan, user);
        return loan;
    }

    public Loan getRepayableOwnedForUpdate(Long loanId, User user) {
        Loan loan = loanRepository.findByIdForUpdateWithUser(loanId)
                .orElseThrow(() -> new BusinessException(ErrorCode.LOAN_NOT_FOUND));

        validateOwnedBy(loan, user);

        loan.validateRepayable();
        return loan;
    }

    private void validateReadableBy(Loan loan, User user) {
        boolean owner = loan.getUser().getId().equals(user.getId());
        boolean admin = user.getRoles().contains(UserRole.ADMIN);

        if (!owner && !admin) {
            throw new BusinessException(ErrorCode.LOAN_ACCESS_DENIED);
        }
    }

    private void validateOwnedBy(Loan loan, User user) {
        if (!loan.getUser().getId().equals(user.getId())) {
            throw new BusinessException(ErrorCode.LOAN_ACCESS_DENIED);
        }
    }
}
