package com.project.fincore.domain.loan.overdue.domain.service;

import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentSchedule;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
public class OverdueInterestCalculator {
    private static final BigDecimal DAYS_PER_YEAR = new BigDecimal("365");
    private static final BigDecimal PERCENT = new BigDecimal("100");

    public BigDecimal calculate(RepaymentSchedule schedule, LocalDate today) {
        long overdueDays = ChronoUnit.DAYS.between(schedule.getDueDate(), today);
        if (overdueDays <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal dailyRate = schedule.getLoan().getOverdueInterestRate()
                .divide(PERCENT, 10, RoundingMode.HALF_UP)
                .divide(DAYS_PER_YEAR, 10, RoundingMode.HALF_UP);

        return schedule.getRemainingAmount()
                .multiply(dailyRate)
                .multiply(new BigDecimal(overdueDays))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
