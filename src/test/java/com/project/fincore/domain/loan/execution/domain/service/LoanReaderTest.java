package com.project.fincore.domain.loan.execution.domain.service;

import com.project.fincore.global.exception.BusinessException;
import com.project.fincore.global.exception.ErrorCode;
import com.project.fincore.domain.loan.execution.domain.entity.Loan;
import com.project.fincore.domain.loan.execution.domain.entity.LoanStatus;
import com.project.fincore.domain.loan.execution.domain.repository.LoanRepository;
import com.project.fincore.domain.loan.execution.domain.service.LoanReader;
import com.project.fincore.domain.user.domain.entity.User;
import com.project.fincore.domain.user.domain.entity.UserRole;
import com.project.fincore.domain.user.domain.entity.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanReaderTest {

    private LoanReader loanReader;

    @Mock
    private LoanRepository loanRepository;

    @BeforeEach
    void setUp() {
        loanReader = new LoanReader(loanRepository);
    }

    @DisplayName("차주는 본인 대출을 조회할 수 있다")
    @Test
    void getReadableByAllowsOwner() {
        User owner = user(1L, UserRole.CUSTOMER);
        Loan loan = loan(owner);
        when(loanRepository.findByIdWithUser(1L)).thenReturn(Optional.of(loan));

        Loan result = loanReader.getReadableBy(1L, owner);

        assertThat(result).isEqualTo(loan);
    }

    @DisplayName("ADMIN은 다른 사용자의 대출을 조회할 수 있다")
    @Test
    void getReadableByAllowsAdmin() {
        User owner = user(1L, UserRole.CUSTOMER);
        User admin = user(2L, UserRole.ADMIN);
        Loan loan = loan(owner);
        when(loanRepository.findByIdWithUser(1L)).thenReturn(Optional.of(loan));

        Loan result = loanReader.getReadableBy(1L, admin);

        assertThat(result).isEqualTo(loan);
    }

    @DisplayName("본인도 ADMIN도 아니면 대출 조회를 거부한다")
    @Test
    void getReadableByRejectsOtherCustomer() {
        User owner = user(1L, UserRole.CUSTOMER);
        User other = user(2L, UserRole.CUSTOMER);
        Loan loan = loan(owner);
        when(loanRepository.findByIdWithUser(1L)).thenReturn(Optional.of(loan));

        assertThatThrownBy(() -> loanReader.getReadableBy(1L, other))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.LOAN_ACCESS_DENIED));
    }

    @DisplayName("대출이 없으면 LOAN_NOT_FOUND 예외를 던진다")
    @Test
    void getReadableByRejectsMissingLoan() {
        User user = user(1L, UserRole.CUSTOMER);
        when(loanRepository.findByIdWithUser(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> loanReader.getReadableBy(1L, user))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.LOAN_NOT_FOUND));
    }

    private Loan loan(User user) {
        return Loan.builder()
                .loanId(1L)
                .user(user)
                .principalAmount(new BigDecimal("1000000.00"))
                .outstandingPrincipal(new BigDecimal("1000000.00"))
                .status(LoanStatus.ACTIVE)
                .build();
    }

    private User user(Long id, UserRole role) {
        return User.builder()
                .id(id)
                .email("user" + id + "@example.com")
                .passwordHash("encoded-password")
                .name("Kim User")
                .phone("010-1234-567" + id)
                .birthDate(LocalDate.of(2000, 1, 1))
                .status(UserStatus.ACTIVE)
                .roles(Set.of(role))
                .build();
    }
}
