package com.project.fincore.domain.loan.repayment.domain.service;

import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentSchedule;
import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentScheduleStatus;
import com.project.fincore.domain.loan.repayment.domain.service.RepaymentAllocation;
import com.project.fincore.domain.loan.repayment.domain.service.RepaymentAllocationPolicy;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class RepaymentAllocationPolicyTest {

    private final RepaymentAllocationPolicy repaymentAllocationPolicy = new RepaymentAllocationPolicy();

    @DisplayName("상환 금액은 연체이자, 이자, 원금 순서로 배분된다")
    @Test
    void allocatePaymentByLateInterestInterestPrincipalOrder() {
        RepaymentSchedule schedule = schedule(BigDecimal.ZERO);

        RepaymentAllocation allocation = repaymentAllocationPolicy.allocate(schedule, new BigDecimal("20000.00"));

        assertThat(allocation.lateInterestPaid()).isEqualByComparingTo("1000.00");
        assertThat(allocation.interestPaid()).isEqualByComparingTo("5000.00");
        assertThat(allocation.principalPaid()).isEqualByComparingTo("14000.00");
        assertThat(allocation.totalPaid()).isEqualByComparingTo("20000.00");
    }

    @DisplayName("이미 일부 납부된 금액은 앞순위 항목부터 납부된 것으로 보고 잔여 항목에 배분한다")
    @Test
    void allocatePaymentAfterPartialPayment() {
        RepaymentSchedule schedule = schedule(new BigDecimal("6000.00"));

        RepaymentAllocation allocation = repaymentAllocationPolicy.allocate(schedule, new BigDecimal("10000.00"));

        assertThat(allocation.lateInterestPaid()).isEqualByComparingTo("0.00");
        assertThat(allocation.interestPaid()).isEqualByComparingTo("0.00");
        assertThat(allocation.principalPaid()).isEqualByComparingTo("10000.00");
    }

    private RepaymentSchedule schedule(BigDecimal paidTotal) {
        return RepaymentSchedule.builder()
                .installmentNo(1)
                .dueDate(LocalDate.of(2026, 6, 22))
                .principalDue(new BigDecimal("100000.00"))
                .interestDue(new BigDecimal("5000.00"))
                .lateInterestDue(new BigDecimal("1000.00"))
                .totalDue(new BigDecimal("106000.00"))
                .paidTotal(paidTotal)
                .status(paidTotal.compareTo(BigDecimal.ZERO) == 0
                        ? RepaymentScheduleStatus.PENDING
                        : RepaymentScheduleStatus.PARTIALLY_PAID)
                .build();
    }
}
