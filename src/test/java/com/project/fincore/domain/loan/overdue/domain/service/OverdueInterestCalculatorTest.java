package com.project.fincore.domain.loan.overdue.domain.service;

import com.project.fincore.domain.loan.execution.domain.entity.Loan;
import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentSchedule;
import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentScheduleStatus;
import com.project.fincore.domain.loan.overdue.domain.service.OverdueInterestCalculator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class OverdueInterestCalculatorTest {

    private final OverdueInterestCalculator overdueInterestCalculator = new OverdueInterestCalculator();

    @DisplayName("연체일수와 연체이율 기준으로 연체이자를 계산한다")
    @Test
    void calculateLateInterest() {
        Loan loan = Loan.builder()
                .overdueInterestRate(new BigDecimal("8.20"))
                .build();
        RepaymentSchedule schedule = RepaymentSchedule.builder()
                .loan(loan)
                .dueDate(LocalDate.of(2026, 5, 1))
                .principalDue(new BigDecimal("100000.00"))
                .interestDue(new BigDecimal("5000.00"))
                .lateInterestDue(BigDecimal.ZERO)
                .totalDue(new BigDecimal("105000.00"))
                .paidTotal(BigDecimal.ZERO)
                .status(RepaymentScheduleStatus.PENDING)
                .build();

        BigDecimal lateInterest = overdueInterestCalculator.calculate(schedule, LocalDate.of(2026, 5, 11));

        assertThat(lateInterest).isEqualByComparingTo("235.89");
    }

    @DisplayName("납기일이 지나지 않았으면 연체이자는 0원이다")
    @Test
    void calculateReturnsZeroBeforeDueDate() {
        Loan loan = Loan.builder()
                .overdueInterestRate(new BigDecimal("8.20"))
                .build();
        RepaymentSchedule schedule = RepaymentSchedule.builder()
                .loan(loan)
                .dueDate(LocalDate.of(2026, 5, 11))
                .principalDue(new BigDecimal("100000.00"))
                .interestDue(new BigDecimal("5000.00"))
                .lateInterestDue(BigDecimal.ZERO)
                .totalDue(new BigDecimal("105000.00"))
                .paidTotal(BigDecimal.ZERO)
                .status(RepaymentScheduleStatus.PENDING)
                .build();

        BigDecimal lateInterest = overdueInterestCalculator.calculate(schedule, LocalDate.of(2026, 5, 11));

        assertThat(lateInterest).isEqualByComparingTo("0.00");
    }
}
