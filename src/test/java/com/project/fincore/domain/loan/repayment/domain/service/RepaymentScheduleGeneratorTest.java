package com.project.fincore.domain.loan.repayment.domain.service;

import com.project.fincore.domain.loan.execution.domain.entity.Loan;
import com.project.fincore.domain.loan.execution.domain.entity.LoanStatus;
import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentSchedule;
import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentScheduleStatus;
import com.project.fincore.domain.loan.repayment.domain.service.LoanInterestCalculator;
import com.project.fincore.domain.loan.repayment.domain.service.RepaymentScheduleGenerator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RepaymentScheduleGeneratorTest {

    private final RepaymentScheduleGenerator repaymentScheduleGenerator =
            new RepaymentScheduleGenerator(new LoanInterestCalculator());

    @DisplayName("대출 기간만큼 월별 상환 스케줄을 생성한다")
    @Test
    void generateCreatesMonthlySchedules() {
        Loan loan = Loan.builder()
                .principalAmount(new BigDecimal("1200000.00"))
                .interestRate(new BigDecimal("5.20"))
                .termMonths(12)
                .status(LoanStatus.ACTIVE)
                .disbursedAt(LocalDateTime.of(2026, 5, 17, 10, 0))
                .build();

        List<RepaymentSchedule> schedules = repaymentScheduleGenerator.generate(loan);

        assertThat(schedules).hasSize(12);
        assertThat(schedules.get(0).getInstallmentNo()).isEqualTo(1);
        assertThat(schedules.get(0).getDueDate()).isEqualTo("2026-06-17");
        assertThat(schedules.get(0).getStatus()).isEqualTo(RepaymentScheduleStatus.PENDING);
        assertThat(schedules.get(0).getPrincipalDue()).isPositive();
        assertThat(schedules.get(0).getInterestDue()).isPositive();
        assertThat(schedules.get(0).getTotalDue())
                .isEqualByComparingTo(schedules.get(0).getPrincipalDue().add(schedules.get(0).getInterestDue()));
        assertThat(schedules.get(11).getDueDate()).isEqualTo("2027-05-17");
    }
}
