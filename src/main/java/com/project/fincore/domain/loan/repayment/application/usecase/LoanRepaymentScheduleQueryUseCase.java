package com.project.fincore.domain.loan.repayment.application.usecase;

import lombok.RequiredArgsConstructor;
import com.project.fincore.domain.loan.execution.domain.service.LoanReader;
import com.project.fincore.domain.loan.repayment.presentation.dto.RepaymentScheduleResponseDto;
import com.project.fincore.domain.loan.repayment.domain.repository.RepaymentScheduleRepository;
import com.project.fincore.global.security.FinCoreUserDetails;
import com.project.fincore.domain.user.domain.service.UserReader;
import com.project.fincore.domain.user.domain.entity.User;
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
