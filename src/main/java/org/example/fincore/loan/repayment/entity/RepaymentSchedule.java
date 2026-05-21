package org.example.fincore.loan.repayment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.fincore.loan.entity.Loan;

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
}
