package com.project.fincore.domain.loan.product.application.usecase;

import lombok.AllArgsConstructor;
import com.project.fincore.global.exception.BusinessException;
import com.project.fincore.global.exception.ErrorCode;
import com.project.fincore.domain.loan.product.presentation.dto.LoanProductsSearchRequestDto;
import com.project.fincore.domain.loan.product.presentation.dto.LoanProductsSearchResponseDto;
import com.project.fincore.domain.loan.product.domain.entity.LoanProduct;
import com.project.fincore.domain.loan.product.domain.repository.LoanProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class LoanProductService {
    private final LoanProductRepository loanProductRepository;

    @Transactional(readOnly = true)
    public Page<LoanProductsSearchResponseDto> getLoanProducts(LoanProductsSearchRequestDto requestDto) {

        Pageable pageable = PageRequest.of(
                requestDto.pageOrDefault(),
                requestDto.sizeOrDefault(),
                toSort(requestDto.sortOrDefault())
        );

        return loanProductRepository.findLoanProductByActive(pageable, true)
                .map(LoanProductsSearchResponseDto::from);
    }

    public LoanProduct getLoanProduct(Long loanProductId) {
        LoanProduct loanProduct = loanProductRepository.findById(loanProductId)
                .orElseThrow(() -> new BusinessException(ErrorCode.LOAN_PRODUCT_NOT_FOUND));

        if(!loanProduct.getActive()) {
            throw new BusinessException(ErrorCode.LOAN_PRODUCT_NOT_ACTIVE);
        }
        return loanProduct;
    }

    private Sort toSort(String sortBy) {
        return switch (sortBy) {
            case "MAX AMOUNT ASC" -> Sort.by(Sort.Direction.ASC, "maxAmount");
            default -> Sort.by(Sort.Direction.ASC, "baseInterestRate");
        };
    }
}
