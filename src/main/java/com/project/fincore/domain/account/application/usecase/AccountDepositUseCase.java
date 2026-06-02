package com.project.fincore.domain.account.application.usecase;

import lombok.AllArgsConstructor;
import com.project.fincore.domain.account.presentation.dto.AccountDepositRequestDto;
import com.project.fincore.domain.account.presentation.dto.AccountDepositResponseDto;
import com.project.fincore.domain.account.domain.entity.Account;
import com.project.fincore.domain.account.domain.repository.AccountTransactionRepository;
import com.project.fincore.domain.account.domain.service.AccountService;
import com.project.fincore.global.security.FinCoreUserDetails;
import com.project.fincore.domain.user.domain.service.UserReader;
import com.project.fincore.domain.user.domain.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class AccountDepositUseCase {
    private AccountService accountService;
    private UserReader userReader;
    private AccountTransactionRepository accountTransactionRepository;

    @Transactional
    public AccountDepositResponseDto deposit(Long accountId, FinCoreUserDetails userDetails, AccountDepositRequestDto accountDepositRequestDto) {
        User user = userReader.getActiveUser(userDetails);

        Account account = accountService.findAccount(user, accountId);

        return accountService.deposit(accountDepositRequestDto.amount(), account);
    }
}
