package com.project.fincore.account.usecase;

import com.project.fincore.domain.account.application.usecase.AccountCreateUseCase;
import com.project.fincore.domain.account.presentation.dto.AccountCreateResponseDto;
import com.project.fincore.domain.account.domain.entity.Account;
import com.project.fincore.domain.account.domain.entity.AccountStatus;
import com.project.fincore.domain.account.domain.service.AccountNumberGenerator;
import com.project.fincore.domain.account.domain.service.AccountService;
import com.project.fincore.global.exception.BusinessException;
import com.project.fincore.global.exception.ErrorCode;
import com.project.fincore.global.security.FinCoreUserDetails;
import com.project.fincore.domain.user.domain.entity.User;
import com.project.fincore.domain.user.domain.entity.UserRole;
import com.project.fincore.domain.user.domain.entity.UserStatus;
import com.project.fincore.domain.user.domain.service.UserReader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountCreateUseCaseTest {

    private AccountCreateUseCase accountCreateUseCase;

    @Mock
    private AccountService accountService;

    @Mock
    private UserReader userReader;

    @Mock
    private AccountNumberGenerator accountNumberGenerator;

    @BeforeEach
    void setUp() {
        accountCreateUseCase = new AccountCreateUseCase(accountService, userReader, accountNumberGenerator);
    }

    @DisplayName("인증 사용자로 계좌번호를 생성하고 계좌를 개설한다")
    @Test
    void createAccountCreatesAccountForAuthenticatedUser() {
        FinCoreUserDetails userDetails = userDetails(1L);
        User user = user(1L);
        Account account = account(10L, user, BigDecimal.ZERO);
        when(userReader.getActiveUser(userDetails)).thenReturn(user);
        when(accountNumberGenerator.generate()).thenReturn("110-000-000001");
        when(accountService.createAccount("110-000-000001", user)).thenReturn(account);

        AccountCreateResponseDto response = accountCreateUseCase.createAccount(userDetails);

        assertThat(response.userId()).isEqualTo(user.getId());
        assertThat(response.accountId()).isEqualTo(account.getId());
        assertThat(response.accountNumber()).isEqualTo(account.getAccountNumber());
        assertThat(response.status()).isEqualTo(AccountStatus.ACTIVE);
        verify(accountNumberGenerator).generate();
    }

    @DisplayName("계좌 생성 시 사용자 조회 실패는 그대로 전파한다")
    @Test
    void createAccountPropagatesUserLookupFailure() {
        FinCoreUserDetails userDetails = userDetails(1L);
        when(userReader.getActiveUser(userDetails))
                .thenThrow(new BusinessException(ErrorCode.USER_NOT_FOUND));

        assertThatThrownBy(() -> accountCreateUseCase.createAccount(userDetails))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.USER_NOT_FOUND));
    }

    private FinCoreUserDetails userDetails(Long id) {
        return new FinCoreUserDetails(
                id,
                "user@example.com",
                "encoded-password",
                UserStatus.ACTIVE,
                List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"))
        );
    }

    private User user(Long id) {
        return User.builder()
                .id(id)
                .email("user@example.com")
                .passwordHash("encoded-password")
                .name("Kim User")
                .phone("010-1234-5678")
                .birthDate(LocalDate.of(2000, 1, 1))
                .status(UserStatus.ACTIVE)
                .roles(Set.of(UserRole.CUSTOMER))
                .build();
    }

    private Account account(Long id, User user, BigDecimal balance) {
        return Account.builder()
                .id(id)
                .user(user)
                .accountNumber("110-000-000001")
                .accountStatus(AccountStatus.ACTIVE)
                .balance(balance)
                .build();
    }
}
