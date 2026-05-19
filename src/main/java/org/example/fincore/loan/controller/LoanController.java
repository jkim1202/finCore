package org.example.fincore.loan.controller;

import lombok.RequiredArgsConstructor;
import org.example.fincore.loan.disbursement.dto.LoanDisbursementResponseDto;
import org.example.fincore.loan.disbursement.usecase.LoanDisbursementUseCase;
import org.example.fincore.security.FinCoreUserDetails;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/loan-applications")
@RequiredArgsConstructor
public class LoanController {
    private final LoanDisbursementUseCase loanDisbursementUseCase;

    @PostMapping("/{applicationId}/disbursement")
    public ResponseEntity<LoanDisbursementResponseDto> disburse(
            @PathVariable Long applicationId,
            @AuthenticationPrincipal FinCoreUserDetails userDetails,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey
    ) {
        return ResponseEntity.ok(
                loanDisbursementUseCase.disburse(applicationId, userDetails, idempotencyKey)
        );
    }
}
