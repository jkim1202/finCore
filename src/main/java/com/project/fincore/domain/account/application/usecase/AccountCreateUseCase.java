package com.project.fincore.domain.account.application.usecase;

import lombok.AllArgsConstructor;
import com.project.fincore.domain.account.presentation.dto.AccountCreateResponseDto;
import com.project.fincore.domain.account.domain.entity.Account;
import com.project.fincore.domain.account.domain.service.AccountNumberGenerator;
import com.project.fincore.domain.account.domain.service.AccountService;
import com.project.fincore.global.security.FinCoreUserDetails;
import com.project.fincore.domain.user.domain.service.UserReader;
import com.project.fincore.domain.user.domain.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class AccountCreateUseCase {
    private final AccountService accountService;
    private final UserReader userReader;
    private final AccountNumberGenerator accountNumberGenerator;

    @Transactional
    public AccountCreateResponseDto createAccount(FinCoreUserDetails userDetails){
        User user = userReader.getActiveUser(userDetails);

        String accountNumber = accountNumberGenerator.generate();

        Account createdAccount = accountService.createAccount(accountNumber, user);

        return AccountCreateResponseDto.from(createdAccount);
    }
}
