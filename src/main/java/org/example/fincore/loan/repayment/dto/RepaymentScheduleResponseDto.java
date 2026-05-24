package org.example.fincore.loan.repayment.dto;

import org.example.fincore.loan.repayment.entity.RepaymentSchedule;
import org.example.fincore.loan.repayment.entity.RepaymentScheduleStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record RepaymentScheduleResponseDto(
        Long scheduleId,
        Integer installmentNo,
        LocalDate dueDate,
        BigDecimal principalDue,
        BigDecimal interestDue,
        BigDecimal lateInterestDue,
        BigDecimal totalDue,
        BigDecimal paidTotal,
        BigDecimal remainingAmount,
        RepaymentScheduleStatus status,
        LocalDateTime paidAt
) {
    public static RepaymentScheduleResponseDto from(RepaymentSchedule schedule) {
        return new RepaymentScheduleResponseDto(
                schedule.getScheduleId(),
                schedule.getInstallmentNo(),
                schedule.getDueDate(),
                schedule.getPrincipalDue(),
                schedule.getInterestDue(),
                schedule.getLateInterestDue(),
                schedule.getTotalDue(),
                schedule.getPaidTotal(),
                schedule.getRemainingAmount(),
                schedule.getStatus(),
                schedule.getPaidAt()
        );
    }
}
