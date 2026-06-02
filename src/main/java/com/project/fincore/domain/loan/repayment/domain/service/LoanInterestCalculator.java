package com.project.fincore.domain.loan.repayment.domain.service;

import com.project.fincore.global.exception.BusinessException;
import com.project.fincore.global.exception.ErrorCode;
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
        if (termMonths <= 0) {
            throw new BusinessException(ErrorCode.LOAN_PRODUCT_INVALID_LOAN_TERM_MONTHS);
        }
        if (principal == null || principal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ErrorCode.LOAN_PRODUCT_INVALID_LOAN_AMOUNT);
        }
        if (annualRate == null || annualRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(ErrorCode.LOAN_PRODUCT_INVALID_INTEREST_RATE);
        }
        BigDecimal monthlyRate = calculateMonthlyRate(annualRate);
        if (monthlyRate.compareTo(BigDecimal.ZERO) == 0) {
            return principal.divide(new BigDecimal(termMonths), 2, RoundingMode.HALF_UP);
        }

        BigDecimal onePlusRate = BigDecimal.ONE.add(monthlyRate);
        BigDecimal factor = onePlusRate.pow(termMonths);
        BigDecimal numerator = principal.multiply(monthlyRate).multiply(factor);
        BigDecimal denominator = factor.subtract(BigDecimal.ONE);
        return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateMonthlyInterest(BigDecimal outstandingPrincipal, BigDecimal monthlyRate) {
        return outstandingPrincipal.multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP);
    }
}
