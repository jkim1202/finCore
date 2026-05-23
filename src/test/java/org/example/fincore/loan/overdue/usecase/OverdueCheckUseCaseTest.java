package org.example.fincore.loan.overdue.usecase;

import org.example.fincore.loan.entity.Loan;
import org.example.fincore.loan.entity.LoanStatus;
import org.example.fincore.loan.overdue.service.OverdueInterestCalculator;
import org.example.fincore.loan.repayment.entity.RepaymentSchedule;
import org.example.fincore.loan.repayment.entity.RepaymentScheduleStatus;
import org.example.fincore.loan.repayment.repository.RepaymentScheduleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OverdueCheckUseCaseTest {

    private OverdueCheckUseCase overdueCheckUseCase;

    @Mock
    private RepaymentScheduleRepository repaymentScheduleRepository;

    @BeforeEach
    void setUp() {
        overdueCheckUseCase = new OverdueCheckUseCase(
                repaymentScheduleRepository,
                new OverdueInterestCalculator()
        );
    }

    @DisplayName("납기일이 지난 미납 스케줄을 연체 처리하고 대출 상태를 OVERDUE로 변경한다")
    @Test
    void checkOverdueMarksSchedulesAndLoansOverdue() {
        Loan loan = Loan.builder()
                .status(LoanStatus.ACTIVE)
                .overdueInterestRate(new BigDecimal("8.20"))
                .build();
        RepaymentSchedule schedule = RepaymentSchedule.builder()
                .loan(loan)
                .dueDate(LocalDate.of(2026, 5, 1))
                .principalDue(new BigDecimal("100000.00"))
                .interestDue(new BigDecimal("5000.00"))
                .lateInterestDue(BigDecimal.ZERO)
                .totalDue(new BigDecimal("105000.00"))
                .paidTotal(BigDecimal.ZERO)
                .status(RepaymentScheduleStatus.PENDING)
                .build();
        when(repaymentScheduleRepository.findOverdueCandidatesForUpdate(LocalDate.of(2026, 5, 11)))
                .thenReturn(List.of(schedule));

        int updatedCount = overdueCheckUseCase.checkOverdue(LocalDate.of(2026, 5, 11));

        assertThat(updatedCount).isEqualTo(1);
        assertThat(schedule.getStatus()).isEqualTo(RepaymentScheduleStatus.OVERDUE);
        assertThat(schedule.getLateInterestDue()).isEqualByComparingTo("235.89");
        assertThat(schedule.getTotalDue()).isEqualByComparingTo("105235.89");
        assertThat(loan.getStatus()).isEqualTo(LoanStatus.OVERDUE);
    }
}
