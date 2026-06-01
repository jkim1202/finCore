package com.project.fincore.domain.loan.repayment.presentation.dto;

import com.project.fincore.domain.loan.execution.domain.entity.Loan;
import com.project.fincore.domain.loan.execution.domain.entity.LoanStatus;
import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentHistory;
import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentSchedule;
import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentScheduleStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LoanRepaymentResponseDto(
        Long loanId,
        Long scheduleId,
        Long repaymentId,
        BigDecimal paymentAmount,
        BigDecimal principalPaid,
        BigDecimal interestPaid,
        BigDecimal lateInterestPaid,
        BigDecimal remainingPrincipal,
        LoanStatus loanStatus,
        RepaymentScheduleStatus scheduleStatus,
        LocalDateTime paidAt
) {
    public static LoanRepaymentResponseDto from(
            Loan loan,
            RepaymentSchedule schedule,
            RepaymentHistory repaymentHistory
    ) {
        return new LoanRepaymentResponseDto(
                loan.getLoanId(),
                schedule.getScheduleId(),
                repaymentHistory.getRepaymentId(),
                repaymentHistory.getPaymentAmount(),
                repaymentHistory.getPrincipalPaid(),
                repaymentHistory.getInterestPaid(),
                repaymentHistory.getLateInterestPaid(),
                loan.getOutstandingPrincipal(),
                loan.getStatus(),
                schedule.getStatus(),
                repaymentHistory.getPaidAt()
        );
    }
}
