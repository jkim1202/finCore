package com.project.fincore.domain.loan.repayment.domain.entity;

import com.project.fincore.global.exception.BusinessException;
import com.project.fincore.global.exception.ErrorCode;
import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentSchedule;
import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentScheduleStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RepaymentScheduleTest {

    @DisplayName("상환 금액이 일부이면 스케줄을 부분 납부 상태로 변경한다")
    @Test
    void payPartially() {
        RepaymentSchedule schedule = schedule();

        schedule.pay(new BigDecimal("40000.00"));

        assertThat(schedule.getPaidTotal()).isEqualByComparingTo("40000.00");
        assertThat(schedule.getStatus()).isEqualTo(RepaymentScheduleStatus.PARTIALLY_PAID);
        assertThat(schedule.getPaidAt()).isNull();
    }

    @DisplayName("잔여 금액을 모두 상환하면 스케줄을 납부 완료 상태로 변경한다")
    @Test
    void payFully() {
        RepaymentSchedule schedule = schedule();

        schedule.pay(new BigDecimal("105000.00"));

        assertThat(schedule.getPaidTotal()).isEqualByComparingTo("105000.00");
        assertThat(schedule.getStatus()).isEqualTo(RepaymentScheduleStatus.PAID);
        assertThat(schedule.getPaidAt()).isNotNull();
    }

    @DisplayName("잔여 금액보다 큰 금액은 상환할 수 없다")
    @Test
    void payRejectsOverPayment() {
        RepaymentSchedule schedule = schedule();

        assertThatThrownBy(() -> schedule.pay(new BigDecimal("105000.01")))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.REPAYMENT_INVALID_AMOUNT));
    }

    @DisplayName("연체 처리하면 스케줄 상태를 OVERDUE로 바꾸고 연체이자를 총 납부액에 반영한다")
    @Test
    void markOverdueUpdatesStatusAndLateInterest() {
        RepaymentSchedule schedule = schedule();

        schedule.markOverdue(new BigDecimal("1000.00"));

        assertThat(schedule.getStatus()).isEqualTo(RepaymentScheduleStatus.OVERDUE);
        assertThat(schedule.getLateInterestDue()).isEqualByComparingTo("1000.00");
        assertThat(schedule.getTotalDue()).isEqualByComparingTo("106000.00");
    }

    @DisplayName("이미 납부 완료된 스케줄은 연체 처리할 수 없다")
    @Test
    void markOverdueRejectsPaidSchedule() {
        RepaymentSchedule schedule = RepaymentSchedule.builder()
                .installmentNo(1)
                .dueDate(LocalDate.of(2026, 6, 22))
                .principalDue(new BigDecimal("100000.00"))
                .interestDue(new BigDecimal("5000.00"))
                .lateInterestDue(BigDecimal.ZERO)
                .totalDue(new BigDecimal("105000.00"))
                .paidTotal(new BigDecimal("105000.00"))
                .status(RepaymentScheduleStatus.PAID)
                .build();

        assertThatThrownBy(() -> schedule.markOverdue(new BigDecimal("1000.00")))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.REPAYMENT_SCHEDULE_INVALID_STATUS));
    }

    private RepaymentSchedule schedule() {
        return RepaymentSchedule.builder()
                .installmentNo(1)
                .dueDate(LocalDate.of(2026, 6, 22))
                .principalDue(new BigDecimal("100000.00"))
                .interestDue(new BigDecimal("5000.00"))
                .lateInterestDue(BigDecimal.ZERO)
                .totalDue(new BigDecimal("105000.00"))
                .paidTotal(BigDecimal.ZERO)
                .status(RepaymentScheduleStatus.PENDING)
                .build();
    }
}
