package com.project.fincore.domain.account.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "account_transaction")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Builder
@ToString
@EntityListeners(AuditingEntityListener.class)
public class AccountTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Column(name = "transaction_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private TransactionType transactionType;

    @Column(name = "amount", nullable = false)
    BigDecimal amount;

    @Column(name = "balance_after", nullable = false)
    BigDecimal balanceAfter;

    @Column(name = "reference_type")
    @Enumerated(EnumType.STRING)
    private TransactionReferenceType referenceType;

    @Column(name = "reference_id")
    private Long referenceId;

    @Column(name = "idempotency_key")
    private String idempotencyKey; // Redis 중복 요청 방지용

    @CreatedDate
    @Column(name = "transacted_at", nullable = false)
    private LocalDateTime transactedAt;

    public static AccountTransaction loanDisbursement(
            Account account,
            BigDecimal amount,
            Long loanId,
            String idempotencyKey
    ) {
        return AccountTransaction.builder()
                .account(account)
                .transactionType(TransactionType.LOAN_DISBURSEMENT)
                .amount(amount)
                .balanceAfter(account.getBalance())
                .referenceType(TransactionReferenceType.LOAN)
                .referenceId(loanId)
                .idempotencyKey(idempotencyKey)
                .build();
    }

    public static AccountTransaction loanRepayment(
            Account account,
            BigDecimal amount,
            Long repaymentHistoryId,
            String idempotencyKey
    ) {
        return AccountTransaction.builder()
                .account(account)
                .transactionType(TransactionType.LOAN_REPAYMENT)
                .amount(amount)
                .balanceAfter(account.getBalance())
                .referenceType(TransactionReferenceType.REPAYMENT_HISTORY)
                .referenceId(repaymentHistoryId)
                .idempotencyKey(idempotencyKey)
                .build();
    }
}
