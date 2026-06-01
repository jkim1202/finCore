package com.project.fincore.domain.loan.repayment.domain.service;

import lombok.RequiredArgsConstructor;
import com.project.fincore.domain.loan.execution.domain.entity.Loan;
import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentSchedule;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class RepaymentScheduleGenerator {
    private final LoanInterestCalculator loanInterestCalculator;

    public List<RepaymentSchedule> generate(Loan loan) {
        BigDecimal monthlyRate = loanInterestCalculator.calculateMonthlyRate(loan.getInterestRate());
        BigDecimal monthlyPayment = loanInterestCalculator.calculateMonthlyPayment(
                loan.getPrincipalAmount(),
                loan.getInterestRate(),
                loan.getTermMonths()
        );

        BigDecimal outstandingPrincipal = loan.getPrincipalAmount();
        LocalDate firstDueDate = loan.getDisbursedAt().toLocalDate().plusMonths(1);
        List<RepaymentSchedule> schedules = new ArrayList<>();

        for (int installmentNo = 1; installmentNo <= loan.getTermMonths(); installmentNo++) {
            BigDecimal interestDue = loanInterestCalculator.calculateMonthlyInterest(outstandingPrincipal, monthlyRate);
            BigDecimal principalDue = monthlyPayment.subtract(interestDue).setScale(2, RoundingMode.HALF_UP);

            if (installmentNo == loan.getTermMonths()) {
                principalDue = outstandingPrincipal;
            }

            schedules.add(RepaymentSchedule.scheduled(
                    loan,
                    installmentNo,
                    firstDueDate.plusMonths(installmentNo - 1L),
                    principalDue,
                    interestDue
            ));
            outstandingPrincipal = outstandingPrincipal.subtract(principalDue);
        }

        return schedules;
    }
}
