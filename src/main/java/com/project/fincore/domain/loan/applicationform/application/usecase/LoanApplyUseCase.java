package com.project.fincore.domain.loan.applicationform.application.usecase;

import lombok.AllArgsConstructor;
import com.project.fincore.domain.account.domain.entity.Account;
import com.project.fincore.domain.account.domain.service.AccountService;
import com.project.fincore.domain.loan.applicationform.presentation.dto.LoanApplicationRequestDto;
import com.project.fincore.domain.loan.applicationform.presentation.dto.LoanApplicationResponseDto;
import com.project.fincore.domain.loan.applicationform.domain.entity.LoanApplication;
import com.project.fincore.domain.loan.applicationform.domain.repository.LoanApplicationRepository;
import com.project.fincore.domain.loan.product.domain.entity.LoanProduct;
import com.project.fincore.domain.loan.product.application.usecase.LoanProductService;
import com.project.fincore.global.security.FinCoreUserDetails;
import com.project.fincore.domain.user.domain.service.UserReader;
import com.project.fincore.domain.user.domain.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class LoanApplyUseCase { // -> ApplyLoanUseCase
    private final AccountService accountService;
    private final UserReader userReader;
    private final LoanProductService loanProductService;
    private final LoanApplicationRepository loanApplicationRepository;

    @Transactional
    // 인식한 문제점 : application 계층이 presentation 계층의 dto + global의 security 의존 중.
    public LoanApplicationResponseDto applyLoan(LoanApplicationRequestDto requestDto, FinCoreUserDetails userDetails) {
        User user = userReader.getActiveUser(userDetails);

        LoanProduct loanProduct = loanProductService.getLoanProduct(requestDto.loanProductId());

        Account account = accountService.findAccountByAccountNumberAndUser(requestDto.disbursementAccount(), user);

        LoanApplication loanApplication = LoanApplication.submit(
                user,
                loanProduct,
                account,
                requestDto.requestedAmount(),
                requestDto.requestedTermMonths(),
                requestDto.annualIncome(),
                requestDto.existingDebtAmount()
        );
        // 인식한 문제점 : dto 의존. 하지만 반환용 dto는 어느정도 사용하는듯.
        return LoanApplicationResponseDto.from(loanApplicationRepository.save(loanApplication));
    }
}
