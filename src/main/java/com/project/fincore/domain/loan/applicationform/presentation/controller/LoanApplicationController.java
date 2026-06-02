package com.project.fincore.domain.loan.applicationform.presentation.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import com.project.fincore.domain.loan.applicationform.presentation.dto.LoanApplicationRequestDto;
import com.project.fincore.domain.loan.applicationform.presentation.dto.LoanApplicationResponseDto;
import com.project.fincore.domain.loan.applicationform.presentation.dto.LoanApplicationSearchResponseDto;
import com.project.fincore.domain.loan.review.presentation.dto.LoanReviewResponseDto;
import com.project.fincore.domain.loan.review.application.usecase.LoanApplicationReviewUseCase;
import com.project.fincore.domain.loan.applicationform.application.usecase.LoanApplicationSearchUseCase;
import com.project.fincore.domain.loan.applicationform.application.usecase.LoanApplyUseCase;
import com.project.fincore.global.security.FinCoreUserDetails;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/loan-applications")
@AllArgsConstructor
@Tag(name = "Loan Applications", description = "대출 신청, 조회, 심사 API")
public class LoanApplicationController {
    private final LoanApplyUseCase loanApplyUseCase;
    private final LoanApplicationSearchUseCase loanApplicationSearchUseCase;
    private final LoanApplicationReviewUseCase loanApplicationReviewUseCase;

    @PostMapping("")
    public ResponseEntity<LoanApplicationResponseDto> createLoanApplication(
            @Valid @RequestBody LoanApplicationRequestDto loanApplicationRequestDto,
            @AuthenticationPrincipal FinCoreUserDetails userDetails
    ){
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(loanApplyUseCase.applyLoan(loanApplicationRequestDto, userDetails));
    }

    @GetMapping("/{applicationId}")
    public ResponseEntity<LoanApplicationSearchResponseDto> getLoanApplication(
            @PathVariable Long applicationId,
            @AuthenticationPrincipal FinCoreUserDetails userDetails
    ){
        return ResponseEntity.ok(
                loanApplicationSearchUseCase.searchLoanApplication(applicationId, userDetails)
        );
    }

    @PostMapping("/{applicationId}/review")
    public ResponseEntity<LoanReviewResponseDto> reviewLoanApplication(
            @PathVariable Long applicationId,
            @AuthenticationPrincipal FinCoreUserDetails userDetails
    ){
        return ResponseEntity.ok(
                loanApplicationReviewUseCase.reviewLoanApplication(applicationId, userDetails)
        );
    }
}
