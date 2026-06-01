package com.project.fincore.domain.loan.repayment.presentation.dto;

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
