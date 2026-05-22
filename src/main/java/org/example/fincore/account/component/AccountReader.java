package org.example.fincore.account.component;

import lombok.RequiredArgsConstructor;
import org.example.fincore.account.entity.Account;
import org.example.fincore.account.entity.AccountStatus;
import org.example.fincore.account.repository.AccountRepository;
import org.example.fincore.common.exception.BusinessException;
import org.example.fincore.common.exception.ErrorCode;
import org.example.fincore.user.entity.User;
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
