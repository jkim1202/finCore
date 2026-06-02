package com.project.fincore.domain.loan.repayment.presentation.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import com.project.fincore.domain.loan.repayment.presentation.dto.LoanRepaymentRequestDto;
import com.project.fincore.domain.loan.repayment.presentation.dto.LoanRepaymentResponseDto;
import com.project.fincore.domain.loan.repayment.presentation.dto.RepaymentScheduleResponseDto;
import com.project.fincore.domain.loan.repayment.application.usecase.LoanRepaymentScheduleQueryUseCase;
import com.project.fincore.domain.loan.repayment.application.usecase.LoanRepaymentUseCase;
import com.project.fincore.global.security.FinCoreUserDetails;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/loans")
@RequiredArgsConstructor
@Tag(name = "Repayments", description = "상환 스케줄 조회와 회차 상환 API")
public class RepaymentController {
    private final LoanRepaymentUseCase loanRepaymentUseCase;
    private final LoanRepaymentScheduleQueryUseCase loanRepaymentScheduleQueryUseCase;

    @GetMapping("/{loanId}/repayment-schedules")
    public ResponseEntity<List<RepaymentScheduleResponseDto>> getRepaymentSchedules(
            @PathVariable Long loanId,
            @AuthenticationPrincipal FinCoreUserDetails userDetails
    ) {
        return ResponseEntity.ok(
                loanRepaymentScheduleQueryUseCase.getRepaymentSchedules(loanId, userDetails)
        );
    }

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
