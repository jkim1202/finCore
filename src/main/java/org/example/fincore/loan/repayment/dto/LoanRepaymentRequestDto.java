package org.example.fincore.loan.repayment.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record LoanRepaymentRequestDto(
        @NotNull
        Long accountId,

        @NotNull
        Long scheduleId,

        @NotNull
        @Positive
        BigDecimal paymentAmount
) {
}
