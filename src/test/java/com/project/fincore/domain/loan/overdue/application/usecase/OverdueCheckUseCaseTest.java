package com.project.fincore.domain.loan.overdue.application.usecase;

import com.project.fincore.domain.loan.overdue.application.usecase.OverdueCheckUseCase;
import com.project.fincore.domain.loan.execution.domain.entity.Loan;
import com.project.fincore.domain.loan.execution.domain.entity.LoanStatus;
import com.project.fincore.domain.loan.overdue.domain.service.OverdueInterestCalculator;
import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentSchedule;
import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentScheduleStatus;
import com.project.fincore.domain.loan.repayment.domain.repository.RepaymentScheduleRepository;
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
