package org.example.fincore.loan.overdue.usecase;

import lombok.RequiredArgsConstructor;
import org.example.fincore.loan.overdue.service.OverdueInterestCalculator;
import org.example.fincore.loan.repayment.entity.RepaymentSchedule;
import org.example.fincore.loan.repayment.repository.RepaymentScheduleRepository;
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
