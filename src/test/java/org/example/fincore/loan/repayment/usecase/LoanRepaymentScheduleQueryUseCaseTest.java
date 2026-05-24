package org.example.fincore.loan.repayment.usecase;

import org.example.fincore.loan.component.LoanReader;
import org.example.fincore.loan.entity.Loan;
import org.example.fincore.loan.entity.LoanStatus;
import org.example.fincore.loan.repayment.dto.RepaymentScheduleResponseDto;
import org.example.fincore.loan.repayment.entity.RepaymentSchedule;
import org.example.fincore.loan.repayment.entity.RepaymentScheduleStatus;
import org.example.fincore.loan.repayment.repository.RepaymentScheduleRepository;
import org.example.fincore.security.FinCoreUserDetails;
import org.example.fincore.user.component.UserReader;
import org.example.fincore.user.entity.User;
import org.example.fincore.user.entity.UserRole;
import org.example.fincore.user.entity.UserStatus;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanRepaymentScheduleQueryUseCaseTest {

    private LoanRepaymentScheduleQueryUseCase loanRepaymentScheduleQueryUseCase;

    @Mock
    private UserReader userReader;

    @Mock
    private LoanReader loanReader;

    @Mock
    private RepaymentScheduleRepository repaymentScheduleRepository;

    @BeforeEach
    void setUp() {
        loanRepaymentScheduleQueryUseCase = new LoanRepaymentScheduleQueryUseCase(
                userReader,
                loanReader,
                repaymentScheduleRepository
        );
    }

    @DisplayName("읽기 가능한 대출의 상환 스케줄을 회차 순서로 조회한다")
    @Test
    void getRepaymentSchedulesReturnsReadableLoanSchedules() {
        FinCoreUserDetails userDetails = userDetails(1L);
        User user = user(1L);
        Loan loan = loan(user);
        when(userReader.getActiveUser(userDetails)).thenReturn(user);
        when(loanReader.getReadableBy(1L, user)).thenReturn(loan);
        when(repaymentScheduleRepository.findAllByLoanLoanIdOrderByInstallmentNoAsc(1L))
                .thenReturn(List.of(
                        schedule(100L, loan, 1, "2026-06-22", "105000.00", "0.00"),
                        schedule(101L, loan, 2, "2026-07-22", "104500.00", "20000.00")
                ));

        List<RepaymentScheduleResponseDto> responses =
                loanRepaymentScheduleQueryUseCase.getRepaymentSchedules(1L, userDetails);

        assertThat(responses).hasSize(2);
        assertThat(responses.get(0).scheduleId()).isEqualTo(100L);
        assertThat(responses.get(0).installmentNo()).isEqualTo(1);
        assertThat(responses.get(0).remainingAmount()).isEqualByComparingTo("105000.00");
        assertThat(responses.get(1).scheduleId()).isEqualTo(101L);
        assertThat(responses.get(1).installmentNo()).isEqualTo(2);
        assertThat(responses.get(1).remainingAmount()).isEqualByComparingTo("84500.00");

        verify(loanReader).getReadableBy(1L, user);
    }

    private FinCoreUserDetails userDetails(Long id) {
        return new FinCoreUserDetails(id, "user@example.com", "encoded-password", UserStatus.ACTIVE,
                List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER")));
    }

    private User user(Long id) {
        return User.builder()
                .id(id)
                .email("user" + id + "@example.com")
                .passwordHash("encoded-password")
                .name("Kim User")
                .phone("010-1234-567" + id)
                .birthDate(LocalDate.of(2000, 1, 1))
                .status(UserStatus.ACTIVE)
                .roles(Set.of(UserRole.CUSTOMER))
                .build();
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

    private RepaymentSchedule schedule(
            Long scheduleId,
            Loan loan,
            Integer installmentNo,
            String dueDate,
            String totalDue,
            String paidTotal
    ) {
        return RepaymentSchedule.builder()
                .scheduleId(scheduleId)
                .loan(loan)
                .installmentNo(installmentNo)
                .dueDate(LocalDate.parse(dueDate))
                .principalDue(new BigDecimal("100000.00"))
                .interestDue(new BigDecimal("5000.00"))
                .lateInterestDue(BigDecimal.ZERO)
                .totalDue(new BigDecimal(totalDue))
                .paidTotal(new BigDecimal(paidTotal))
                .status(BigDecimal.ZERO.compareTo(new BigDecimal(paidTotal)) == 0
                        ? RepaymentScheduleStatus.PENDING
                        : RepaymentScheduleStatus.PARTIALLY_PAID)
                .build();
    }
}
