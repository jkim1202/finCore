package com.project.fincore.domain.account.application.usecase;

import lombok.AllArgsConstructor;
import com.project.fincore.domain.account.presentation.dto.AccountWithdrawRequestDto;
import com.project.fincore.domain.account.presentation.dto.AccountWithdrawResponseDto;
import com.project.fincore.domain.account.domain.entity.Account;
import com.project.fincore.domain.account.domain.service.AccountService;
import com.project.fincore.global.security.FinCoreUserDetails;
import com.project.fincore.domain.user.domain.service.UserReader;
import com.project.fincore.domain.user.domain.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class AccountWithdrawUseCase {
    private final AccountService accountService;
    private final UserReader userReader;

    @Transactional
    public AccountWithdrawResponseDto withdraw(Long accountId, FinCoreUserDetails userDetails, AccountWithdrawRequestDto accountWithdrawRequestDto) {
        User user = userReader.getActiveUser(userDetails);

        // 계좌 (비관적) 락 획득 시도
        Account account = accountService.findAccountForUpdate(user, accountId);

        return AccountWithdrawResponseDto.from(accountService.withdraw(accountWithdrawRequestDto.amount(), account));
    }
}
