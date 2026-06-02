package com.project.fincore.domain.loan.product.presentation.dto;

import com.project.fincore.domain.loan.product.domain.entity.LoanProduct;

import java.math.BigDecimal;

public record LoanProductsSearchResponseDto(
        Long loanProductId,
        String productName,
        BigDecimal minAmount,
        BigDecimal maxAmount,
        BigDecimal baseInterestRate,
        BigDecimal overdueInterestRate,
        Integer minTermMonths,
        Integer maxTermMonths,
        Boolean active
) {
    public static LoanProductsSearchResponseDto from(LoanProduct loanProduct) {
        return new LoanProductsSearchResponseDto(
                loanProduct.getLoanProductId(),
                loanProduct.getProductName(),
                loanProduct.getMinAmount(),
                loanProduct.getMaxAmount(),
                loanProduct.getBaseInterestRate(),
                loanProduct.getOverdueInterestRate(),
                loanProduct.getMinTermMonths(),
                loanProduct.getMaxTermMonths(),
                loanProduct.getActive()
        );
    }
}
