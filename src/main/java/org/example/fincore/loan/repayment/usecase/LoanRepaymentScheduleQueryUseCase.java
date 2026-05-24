package org.example.fincore.loan.repayment.usecase;

import lombok.RequiredArgsConstructor;
import org.example.fincore.loan.component.LoanReader;
import org.example.fincore.loan.repayment.dto.RepaymentScheduleResponseDto;
import org.example.fincore.loan.repayment.repository.RepaymentScheduleRepository;
import org.example.fincore.security.FinCoreUserDetails;
import org.example.fincore.user.component.UserReader;
import org.example.fincore.user.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanRepaymentScheduleQueryUseCase {
    private final UserReader userReader;
    private final LoanReader loanReader;
    private final RepaymentScheduleRepository repaymentScheduleRepository;

    @Transactional(readOnly = true)
    public List<RepaymentScheduleResponseDto> getRepaymentSchedules(
            Long loanId,
            FinCoreUserDetails userDetails
    ) {
        User user = userReader.getActiveUser(userDetails);
        loanReader.getReadableBy(loanId, user);

        return repaymentScheduleRepository.findAllByLoanLoanIdOrderByInstallmentNoAsc(loanId)
                .stream()
                .map(RepaymentScheduleResponseDto::from)
                .toList();
    }
}
