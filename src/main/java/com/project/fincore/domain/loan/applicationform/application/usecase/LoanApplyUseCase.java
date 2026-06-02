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
public class LoanApplyUseCase {
    private final AccountService accountService;
    private final UserReader userReader;
    private final LoanProductService loanProductService;
    private final LoanApplicationRepository loanApplicationRepository;

    @Transactional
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

        return LoanApplicationResponseDto.from(loanApplicationRepository.save(loanApplication));
    }
}
