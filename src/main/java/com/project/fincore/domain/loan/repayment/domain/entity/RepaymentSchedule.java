package com.project.fincore.domain.loan.repayment.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import com.project.fincore.domain.loan.execution.domain.entity.Loan;
import com.project.fincore.global.exception.BusinessException;
import com.project.fincore.global.exception.ErrorCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "repayment_schedule")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Builder
@ToString
public class RepaymentSchedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "schedule_id")
    private Long scheduleId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_id", nullable = false)
    private Loan loan;

    @Column(name = "installment_no", nullable = false)
    private Integer installmentNo;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "principal_due", nullable = false)
    private BigDecimal principalDue;

    @Column(name = "interest_due", nullable = false)
    private BigDecimal interestDue;

    @Column(name = "late_interest_due", nullable = false)
    private BigDecimal lateInterestDue;

    @Column(name = "total_due", nullable = false)
    private BigDecimal totalDue;

    @Column(name = "paid_total", nullable = false)
    private BigDecimal paidTotal;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private RepaymentScheduleStatus status;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    public static RepaymentSchedule scheduled(
            Loan loan,
            Integer installmentNo,
            LocalDate dueDate,
            BigDecimal principalDue,
            BigDecimal interestDue
    ) {
        BigDecimal totalDue = principalDue.add(interestDue);

        return RepaymentSchedule.builder()
                .loan(loan)
                .installmentNo(installmentNo)
                .dueDate(dueDate)
                .principalDue(principalDue)
                .interestDue(interestDue)
                .lateInterestDue(BigDecimal.ZERO)
                .totalDue(totalDue)
                .paidTotal(BigDecimal.ZERO)
                .status(RepaymentScheduleStatus.PENDING)
                .build();
    }

    public void pay(BigDecimal paymentAmount) {
        validatePayable();
        if (paymentAmount == null || paymentAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ErrorCode.REPAYMENT_INVALID_AMOUNT);
        }

        BigDecimal remainingAmount = getRemainingAmount();
        if (paymentAmount.compareTo(remainingAmount) > 0) {
            throw new BusinessException(ErrorCode.REPAYMENT_INVALID_AMOUNT);
        }

        this.paidTotal = this.paidTotal.add(paymentAmount);
        if (this.paidTotal.compareTo(totalDue) == 0) {
            this.status = RepaymentScheduleStatus.PAID;
            this.paidAt = LocalDateTime.now();
            return;
        }

        this.status = RepaymentScheduleStatus.PARTIALLY_PAID;
    }

    public BigDecimal getRemainingAmount() {
        return totalDue.subtract(paidTotal);
    }

    public void validatePayable() {
        if (!RepaymentScheduleStatus.PENDING.equals(status) && !RepaymentScheduleStatus.OVERDUE.equals(status)
                && !RepaymentScheduleStatus.PARTIALLY_PAID.equals(status)) {
            throw new BusinessException(ErrorCode.REPAYMENT_SCHEDULE_INVALID_STATUS);
        }
    }

    public void markOverdue(BigDecimal lateInterestDue) {
        if (RepaymentScheduleStatus.PAID.equals(status)) {
            throw new BusinessException(ErrorCode.REPAYMENT_SCHEDULE_INVALID_STATUS);
        }
        if (lateInterestDue == null || lateInterestDue.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(ErrorCode.REPAYMENT_INVALID_AMOUNT);
        }

        this.status = RepaymentScheduleStatus.OVERDUE;
        this.lateInterestDue = lateInterestDue;
        this.totalDue = principalDue.add(interestDue).add(lateInterestDue);
    }
}
