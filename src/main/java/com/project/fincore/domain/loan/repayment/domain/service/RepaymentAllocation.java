package com.project.fincore.domain.loan.repayment.domain.service;

import java.math.BigDecimal;

public record RepaymentAllocation(
        BigDecimal principalPaid,
        BigDecimal interestPaid,
        BigDecimal lateInterestPaid
) {
    public BigDecimal totalPaid() {
        return principalPaid.add(interestPaid).add(lateInterestPaid);
    }
}
