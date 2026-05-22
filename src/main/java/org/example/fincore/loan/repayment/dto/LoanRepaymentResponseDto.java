package org.example.fincore.loan.repayment.dto;

import org.example.fincore.loan.entity.Loan;
import org.example.fincore.loan.entity.LoanStatus;
import org.example.fincore.loan.repayment.entity.RepaymentHistory;
import org.example.fincore.loan.repayment.entity.RepaymentSchedule;
import org.example.fincore.loan.repayment.entity.RepaymentScheduleStatus;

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
