package com.project.fincore.domain.loan.repayment.domain.service;

import lombok.RequiredArgsConstructor;
import com.project.fincore.global.exception.BusinessException;
import com.project.fincore.global.exception.ErrorCode;
import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentSchedule;
import com.project.fincore.domain.loan.repayment.domain.repository.RepaymentScheduleRepository;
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
