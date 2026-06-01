package com.project.fincore.domain.account.presentation.dto;

import com.project.fincore.domain.account.domain.entity.Account;
import com.project.fincore.domain.account.domain.entity.AccountStatus;

import java.math.BigDecimal;

public record AccountDetailResponseDto(
        Long accountId,
        String accountNumber,
        AccountStatus accountStatus,
        BigDecimal balance
) {
    public static AccountDetailResponseDto from(Account account) {
        return new AccountDetailResponseDto(
                account.getId(),
                account.getAccountNumber(),
                account.getAccountStatus(),
                account.getBalance()
        );
    }
}
