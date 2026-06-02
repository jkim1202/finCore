package com.project.fincore.domain.account.presentation.controller;

import com.project.fincore.domain.account.presentation.dto.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import com.project.fincore.domain.account.application.usecase.AccountCreateUseCase;
import com.project.fincore.domain.account.application.usecase.AccountDepositUseCase;
import com.project.fincore.domain.account.application.usecase.AccountQueryUseCase;
import com.project.fincore.domain.account.application.usecase.AccountWithdrawUseCase;
import com.project.fincore.global.security.FinCoreUserDetails;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/accounts")
@AllArgsConstructor
@Tag(name = "Accounts", description = "계좌 생성, 조회, 입금, 출금 API")
public class AccountController {
    private final AccountCreateUseCase accountCreateUseCase;
    private final AccountQueryUseCase accountQueryUseCase;
    private final AccountDepositUseCase accountDepositUseCase;
    private final AccountWithdrawUseCase accountWithdrawUseCase;

    @PostMapping
    public ResponseEntity<AccountCreateResponseDto> createAccount(@AuthenticationPrincipal FinCoreUserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(accountCreateUseCase.createAccount(userDetails));
    }

    @GetMapping("/{accountId}")
    public ResponseEntity<AccountDetailResponseDto> getAccount(
            @PathVariable Long accountId,
            @AuthenticationPrincipal FinCoreUserDetails userDetails
    ) {
        return ResponseEntity.ok(accountQueryUseCase.getAccountDetail(accountId, userDetails));
    }

    @PostMapping("/{accountId}/deposit")
    public ResponseEntity<AccountDepositResponseDto> deposit(
            @PathVariable Long accountId,
            @AuthenticationPrincipal FinCoreUserDetails userDetails,
            @Valid @RequestBody AccountDepositRequestDto request
    ) {
        AccountDepositResponseDto response =
                accountDepositUseCase.deposit(accountId, userDetails, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{accountId}/withdraw")
    public ResponseEntity<AccountWithdrawResponseDto> withdraw(
            @PathVariable Long accountId,
            @AuthenticationPrincipal FinCoreUserDetails userDetails,
            @Valid @RequestBody AccountWithdrawRequestDto request
    ) {
        AccountWithdrawResponseDto response =
                accountWithdrawUseCase.withdraw(accountId, userDetails, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
