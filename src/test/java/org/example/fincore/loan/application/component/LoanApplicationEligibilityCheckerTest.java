package org.example.fincore.loan.application.component;

import org.example.fincore.common.exception.BusinessException;
import org.example.fincore.common.exception.ErrorCode;
import org.example.fincore.loan.application.entity.LoanApplicationStatus;
import org.example.fincore.loan.application.repository.LoanApplicationRepository;
import org.example.fincore.loan.entity.LoanStatus;
import org.example.fincore.loan.repository.LoanRepository;
import org.example.fincore.user.entity.User;
import org.example.fincore.user.entity.UserRole;
import org.example.fincore.user.entity.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanApplicationEligibilityCheckerTest {
    private LoanApplicationEligibilityChecker loanApplicationEligibilityChecker;

    @Mock
    private LoanApplicationRepository loanApplicationRepository;

    @Mock
    private LoanRepository loanRepository;

    @BeforeEach
    void setUp() {
        loanApplicationEligibilityChecker = new LoanApplicationEligibilityChecker(
                loanApplicationRepository,
                loanRepository
        );
    }

    @DisplayName("진행 중인 대출 신청이 있으면 새 신청을 거절한다")
    @Test
    @SuppressWarnings("unchecked")
    void validateCanApplyRejectsInProgressApplication() {
        User user = user();
        when(loanApplicationRepository.existsByUserAndStatusIn(
                org.mockito.ArgumentMatchers.eq(user),
                org.mockito.ArgumentMatchers.anyCollection()
        )).thenReturn(true);

        assertThatThrownBy(() -> loanApplicationEligibilityChecker.validateCanApply(user))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode())
                                .isEqualTo(ErrorCode.LOAN_APPLICATION_ALREADY_IN_PROGRESS));

        ArgumentCaptor<Collection<LoanApplicationStatus>> statusCaptor = ArgumentCaptor.forClass(Collection.class);
        verify(loanApplicationRepository).existsByUserAndStatusIn(
                org.mockito.ArgumentMatchers.eq(user),
                statusCaptor.capture()
        );
        assertThat(statusCaptor.getValue()).containsExactly(
                LoanApplicationStatus.SUBMITTED,
                LoanApplicationStatus.UNDER_REVIEW,
                LoanApplicationStatus.APPROVED
        );
        verifyNoInteractions(loanRepository);
    }

    @DisplayName("진행 중인 대출이 있으면 새 신청을 거절한다")
    @Test
    @SuppressWarnings("unchecked")
    void validateCanApplyRejectsInProgressLoan() {
        User user = user();
        when(loanApplicationRepository.existsByUserAndStatusIn(
                org.mockito.ArgumentMatchers.eq(user),
                org.mockito.ArgumentMatchers.anyCollection()
        )).thenReturn(false);
        when(loanRepository.existsByUserAndStatusIn(
                org.mockito.ArgumentMatchers.eq(user),
                org.mockito.ArgumentMatchers.anyCollection()
        )).thenReturn(true);

        assertThatThrownBy(() -> loanApplicationEligibilityChecker.validateCanApply(user))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.LOAN_ALREADY_IN_PROGRESS));

        ArgumentCaptor<Collection<LoanStatus>> statusCaptor = ArgumentCaptor.forClass(Collection.class);
        verify(loanRepository).existsByUserAndStatusIn(
                org.mockito.ArgumentMatchers.eq(user),
                statusCaptor.capture()
        );
        assertThat(statusCaptor.getValue()).containsExactly(
                LoanStatus.PENDING_DISBURSEMENT,
                LoanStatus.ACTIVE,
                LoanStatus.OVERDUE
        );
    }

    @DisplayName("진행 중인 신청과 대출이 없으면 새 신청을 허용한다")
    @Test
    void validateCanApplyAllowsCustomerWithoutInProgressLoanFlow() {
        User user = user();
        when(loanApplicationRepository.existsByUserAndStatusIn(
                org.mockito.ArgumentMatchers.eq(user),
                org.mockito.ArgumentMatchers.anyCollection()
        )).thenReturn(false);
        when(loanRepository.existsByUserAndStatusIn(
                org.mockito.ArgumentMatchers.eq(user),
                org.mockito.ArgumentMatchers.anyCollection()
        )).thenReturn(false);

        loanApplicationEligibilityChecker.validateCanApply(user);

        verify(loanApplicationRepository).existsByUserAndStatusIn(
                org.mockito.ArgumentMatchers.eq(user),
                org.mockito.ArgumentMatchers.anyCollection()
        );
        verify(loanRepository).existsByUserAndStatusIn(
                org.mockito.ArgumentMatchers.eq(user),
                org.mockito.ArgumentMatchers.anyCollection()
        );
    }

    private User user() {
        return User.builder()
                .id(1L)
                .email("user@example.com")
                .passwordHash("encoded-password")
                .name("Kim User")
                .phone("010-1234-5678")
                .birthDate(LocalDate.of(2000, 1, 1))
                .status(UserStatus.ACTIVE)
                .roles(Set.of(UserRole.CUSTOMER))
                .build();
    }
}
