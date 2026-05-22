package org.example.fincore.loan.component;

import lombok.RequiredArgsConstructor;
import org.example.fincore.common.exception.BusinessException;
import org.example.fincore.common.exception.ErrorCode;
import org.example.fincore.loan.entity.Loan;
import org.example.fincore.loan.repository.LoanRepository;
import org.example.fincore.user.entity.User;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LoanReader {
    private final LoanRepository loanRepository;

    public Loan getRepayableOwnedForUpdate(Long loanId, User user) {
        Loan loan = loanRepository.findByIdForUpdateWithUser(loanId)
                .orElseThrow(() -> new BusinessException(ErrorCode.LOAN_NOT_FOUND));

        if (!loan.getUser().getId().equals(user.getId())) {
            throw new BusinessException(ErrorCode.LOAN_ACCESS_DENIED);
        }

        loan.validateRepayable();
        return loan;
    }
}
