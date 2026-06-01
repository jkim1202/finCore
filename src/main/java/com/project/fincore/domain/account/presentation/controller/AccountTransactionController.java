package com.project.fincore.domain.account.presentation.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import com.project.fincore.domain.account.presentation.dto.TransactionViewRequestDto;
import com.project.fincore.domain.account.presentation.dto.TransactionViewResponseDto;
import com.project.fincore.domain.account.application.usecase.AccountQueryUseCase;
import com.project.fincore.global.security.FinCoreUserDetails;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/accounts")
@AllArgsConstructor
@Tag(name = "Account Transactions", description = "계좌 거래내역 조회 API")
public class AccountTransactionController {
    private final AccountQueryUseCase accountQueryUseCase;

    @GetMapping("/{accountId}/transactions")
    public ResponseEntity<Page<TransactionViewResponseDto>> getTransactions(
            @PathVariable Long accountId,
            @AuthenticationPrincipal FinCoreUserDetails userDetails,
            @Valid @ModelAttribute TransactionViewRequestDto request
    ) {
        Page<TransactionViewResponseDto> response =
                accountQueryUseCase.getTransactions(accountId, userDetails, request);

        return  ResponseEntity.ok(response);
    }

    @GetMapping("/transactions/{transactionId}")
    public ResponseEntity<TransactionViewResponseDto> getTransactions(
            @PathVariable Long transactionId,
            @AuthenticationPrincipal FinCoreUserDetails userDetails
    ) {
        TransactionViewResponseDto response =
                accountQueryUseCase.getTransaction(transactionId, userDetails);

        return  ResponseEntity.ok(response);
    }
}
