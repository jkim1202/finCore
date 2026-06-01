package com.project.fincore.domain.loan.applicationform.presentation.dto;

import com.project.fincore.domain.loan.applicationform.domain.entity.LoanApplication;
import com.project.fincore.domain.loan.applicationform.domain.entity.LoanApplicationStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LoanApplicationResponseDto(
        Long applicationId,
        String userName,
        String loanProductName,
        String disbursementAccountNumber,
        BigDecimal requestedAmount,
        Integer requestedTermMonths,
        LoanApplicationStatus status,
        LocalDateTime submittedAt
        ) {
    public static LoanApplicationResponseDto from(LoanApplication loanApplication) {
        return new LoanApplicationResponseDto(
                loanApplication.getApplication_id(),
                loanApplication.getUser().getName(),
                loanApplication.getLoanProduct().getProductName(),
                loanApplication.getDisbursementAccount().getAccountNumber(),
                loanApplication.getRequestedAmount(),
                loanApplication.getRequestedTermMonths(),
                loanApplication.getStatus(),
                loanApplication.getSubmittedAt()
        );
    }
}
