package com.project.fincore.domain.loan.product.presentation.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import com.project.fincore.domain.loan.product.presentation.dto.LoanProductsSearchRequestDto;
import com.project.fincore.domain.loan.product.presentation.dto.LoanProductsSearchResponseDto;
import com.project.fincore.domain.loan.product.application.usecase.LoanProductService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/loan-products")
@AllArgsConstructor
@Tag(name = "Loan Products", description = "대출 상품 조회 API")
public class LoanProductController {
    private final LoanProductService loanService;

    @GetMapping("")
    public ResponseEntity<Page<LoanProductsSearchResponseDto>> getLoanProducts(
            @Valid @ModelAttribute LoanProductsSearchRequestDto loanProductsSearchRequestDto
    ) {
        return ResponseEntity.ok(loanService.getLoanProducts(loanProductsSearchRequestDto));
    }
}
