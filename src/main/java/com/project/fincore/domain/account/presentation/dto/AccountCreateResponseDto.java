package com.project.fincore.domain.account.presentation.dto;

import com.project.fincore.domain.account.domain.entity.Account;
import com.project.fincore.domain.account.domain.entity.AccountStatus;

import java.time.LocalDateTime;

public record AccountCreateResponseDto(
        Long userId,
        Long accountId,
        String accountNumber,
        AccountStatus status,
        LocalDateTime createAt
) {
    public static AccountCreateResponseDto from(Account account){
        return new AccountCreateResponseDto(
                account.getUser().getId(),
                account.getId(),
                account.getAccountNumber(),
                account.getAccountStatus(),
                account.getCreatedAt()
        );
    }
}
