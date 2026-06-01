package com.project.fincore.domain.account.domain.service;

import lombok.RequiredArgsConstructor;
import com.project.fincore.domain.account.domain.entity.Account;
import com.project.fincore.domain.account.domain.entity.AccountStatus;
import com.project.fincore.domain.account.domain.repository.AccountRepository;
import com.project.fincore.global.exception.BusinessException;
import com.project.fincore.global.exception.ErrorCode;
import com.project.fincore.domain.user.domain.entity.User;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AccountReader {
    private final AccountRepository accountRepository;

    public Account getActiveForUpdate(Long accountId) {
        Account account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND));

        validateActive(account);
        return account;
    }

    public Account getActiveOwnedForUpdate(Long accountId, User user) {
        Account account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND));

        if (!account.getUser().getId().equals(user.getId())) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_BELONG_TO_USER);
        }

        validateActive(account);
        return account;
    }

    private void validateActive(Account account) {
        if (!AccountStatus.ACTIVE.equals(account.getAccountStatus())) {
            throw new BusinessException(ErrorCode.ACCOUNT_STATUS_NOT_ACTIVE);
        }
    }
}
