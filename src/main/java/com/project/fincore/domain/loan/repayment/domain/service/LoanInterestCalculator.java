package com.project.fincore.domain.loan.repayment.domain.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class LoanInterestCalculator {
    private static final BigDecimal MONTHS_PER_YEAR = new BigDecimal("12");
    private static final BigDecimal PERCENT = new BigDecimal("100");

    public BigDecimal calculateMonthlyRate(BigDecimal annualRate) {
        return annualRate
                .divide(PERCENT, 10, RoundingMode.HALF_UP)
                .divide(MONTHS_PER_YEAR, 10, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateMonthlyPayment(BigDecimal principal, BigDecimal annualRate, int termMonths) {
        BigDecimal monthlyRate = calculateMonthlyRate(annualRate);
        if (monthlyRate.compareTo(BigDecimal.ZERO) == 0) {
            return principal.divide(new BigDecimal(termMonths), 2, RoundingMode.HALF_UP);
        }

        double rate = monthlyRate.doubleValue();
        double factor = Math.pow(1 + rate, termMonths);
        double payment = principal.doubleValue() * rate * factor / (factor - 1);
        return BigDecimal.valueOf(payment).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateMonthlyInterest(BigDecimal outstandingPrincipal, BigDecimal monthlyRate) {
        return outstandingPrincipal.multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP);
    }
}
