package org.example.fincore.loan.repayment.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.fincore.loan.repayment.dto.LoanRepaymentRequestDto;
import org.example.fincore.loan.repayment.dto.LoanRepaymentResponseDto;
import org.example.fincore.loan.repayment.usecase.LoanRepaymentUseCase;
import org.example.fincore.security.FinCoreUserDetails;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/loans")
@RequiredArgsConstructor
public class RepaymentController {
    private final LoanRepaymentUseCase loanRepaymentUseCase;

    @PostMapping("/{loanId}/repayments")
    public ResponseEntity<LoanRepaymentResponseDto> repay(
            @PathVariable Long loanId,
            @AuthenticationPrincipal FinCoreUserDetails userDetails,
            @Valid @RequestBody LoanRepaymentRequestDto request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey
    ) {
        return ResponseEntity.ok(
                loanRepaymentUseCase.repay(loanId, userDetails, request, idempotencyKey)
        );
    }
}
