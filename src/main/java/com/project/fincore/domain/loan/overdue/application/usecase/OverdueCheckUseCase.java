package com.project.fincore.domain.loan.overdue.application.usecase;

import lombok.RequiredArgsConstructor;
import com.project.fincore.domain.loan.overdue.domain.service.OverdueInterestCalculator;
import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentSchedule;
import com.project.fincore.domain.loan.repayment.domain.repository.RepaymentScheduleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OverdueCheckUseCase {
    private final RepaymentScheduleRepository repaymentScheduleRepository;
    private final OverdueInterestCalculator overdueInterestCalculator;

    @Transactional
    public int checkOverdue(LocalDate today) {
        List<RepaymentSchedule> schedules = repaymentScheduleRepository.findOverdueCandidatesForUpdate(today);

        for (RepaymentSchedule schedule : schedules) {
            BigDecimal lateInterestDue = overdueInterestCalculator.calculate(schedule, today);
            schedule.markOverdue(lateInterestDue);
            schedule.getLoan().markOverdueIfNeeded();
        }

        return schedules.size();
    }
}
