package com.project.fincore.domain.loan.repayment.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import com.project.fincore.domain.account.domain.entity.Account;
import com.project.fincore.domain.loan.execution.domain.entity.Loan;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "repayment_history")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Builder
@ToString
@EntityListeners(AuditingEntityListener.class)
public class RepaymentHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "repayment_id")
    private Long repaymentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_id", nullable = false)
    private Loan loan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id", nullable = false)
    private RepaymentSchedule schedule;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_type", nullable = false)
    private RepaymentPaymentType paymentType;

    @Column(name = "payment_amount", nullable = false)
    private BigDecimal paymentAmount;

    @Column(name = "principal_paid", nullable = false)
    private BigDecimal principalPaid;

    @Column(name = "interest_paid", nullable = false)
    private BigDecimal interestPaid;

    @Column(name = "late_interest_paid", nullable = false)
    private BigDecimal lateInterestPaid;

    @CreatedDate
    @Column(name = "paid_at", nullable = false)
    private LocalDateTime paidAt;

    public static RepaymentHistory regular(
            Loan loan,
            RepaymentSchedule schedule,
            Account account,
            BigDecimal paymentAmount,
            BigDecimal principalPaid,
            BigDecimal interestPaid,
            BigDecimal lateInterestPaid
    ) {
        RepaymentPaymentType paymentType = schedule.getRemainingAmount().compareTo(paymentAmount) == 0
                ? RepaymentPaymentType.REGULAR
                : RepaymentPaymentType.PARTIAL;

        return RepaymentHistory.builder()
                .loan(loan)
                .schedule(schedule)
                .account(account)
                .paymentType(paymentType)
                .paymentAmount(paymentAmount)
                .principalPaid(principalPaid)
                .interestPaid(interestPaid)
                .lateInterestPaid(lateInterestPaid)
                .build();
    }
}
