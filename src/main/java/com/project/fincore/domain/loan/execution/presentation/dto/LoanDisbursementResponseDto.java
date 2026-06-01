package com.project.fincore.domain.loan.execution.presentation.dto;

import com.project.fincore.domain.loan.execution.domain.entity.Loan;
import com.project.fincore.domain.loan.execution.domain.entity.LoanStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record LoanDisbursementResponseDto(
        Long loanId,
        Long applicationId,
        BigDecimal disbursedAmount,
        String disbursementAccountNumber,
        LoanStatus loanStatus,
        Integer scheduleCount,
        LocalDateTime disbursedAt,
        LocalDate maturityDate
) {
    public static LoanDisbursementResponseDto of(Loan loan, int scheduleCount) {
        return new LoanDisbursementResponseDto(
                loan.getLoanId(),
                loan.getApplication().getApplication_id(),
                loan.getPrincipalAmount(),
                loan.getDisbursementAccount().getAccountNumber(),
                loan.getStatus(),
                scheduleCount,
                loan.getDisbursedAt(),
                loan.getMaturityDate()
        );
    }
}
