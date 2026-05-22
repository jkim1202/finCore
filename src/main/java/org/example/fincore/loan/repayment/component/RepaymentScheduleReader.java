package org.example.fincore.loan.repayment.component;

import lombok.RequiredArgsConstructor;
import org.example.fincore.common.exception.BusinessException;
import org.example.fincore.common.exception.ErrorCode;
import org.example.fincore.loan.repayment.entity.RepaymentSchedule;
import org.example.fincore.loan.repayment.repository.RepaymentScheduleRepository;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RepaymentScheduleReader {
    private final RepaymentScheduleRepository repaymentScheduleRepository;

    public RepaymentSchedule getPayableForUpdate(Long loanId, Long scheduleId) {
        RepaymentSchedule schedule = repaymentScheduleRepository.findByLoanIdAndScheduleIdForUpdate(loanId, scheduleId)
                .orElseThrow(() -> new BusinessException(ErrorCode.REPAYMENT_SCHEDULE_NOT_FOUND));
        schedule.validatePayable();
        return schedule;
    }
}
