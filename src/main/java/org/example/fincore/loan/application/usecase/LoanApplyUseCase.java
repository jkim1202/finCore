package org.example.fincore.loan.application.usecase;

import lombok.AllArgsConstructor;
import org.example.fincore.account.entity.Account;
import org.example.fincore.account.service.AccountService;
import org.example.fincore.common.idempotency.IdempotencyKeyManager;
import org.example.fincore.loan.application.component.LoanApplicationEligibilityChecker;
import org.example.fincore.loan.application.dto.LoanApplicationRequestDto;
import org.example.fincore.loan.application.dto.LoanApplicationResponseDto;
import org.example.fincore.loan.application.entity.LoanApplication;
import org.example.fincore.loan.application.repository.LoanApplicationRepository;
import org.example.fincore.loan.product.entity.LoanProduct;
import org.example.fincore.loan.product.service.LoanProductService;
import org.example.fincore.security.FinCoreUserDetails;
import org.example.fincore.user.component.UserReader;
import org.example.fincore.user.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class LoanApplyUseCase {
    private static final String IDEMPOTENCY_NAMESPACE = "loan-application";

    private final AccountService accountService;
    private final UserReader userReader;
    private final IdempotencyKeyManager idempotencyKeyManager;
    private final LoanApplicationEligibilityChecker loanApplicationEligibilityChecker;
    private final LoanProductService loanProductService;
    private final LoanApplicationRepository loanApplicationRepository;

    @Transactional
    public LoanApplicationResponseDto applyLoan(
            LoanApplicationRequestDto requestDto,
            FinCoreUserDetails userDetails,
            String idempotencyKey
    ) {
        User user = userReader.getActiveUser(userDetails);
        String redisKey = idempotencyKeyManager.acquire(IDEMPOTENCY_NAMESPACE, user.getId(), idempotencyKey);

        try {
            LoanProduct loanProduct = loanProductService.getLoanProduct(requestDto.loanProductId());

            Account account = accountService.findAccountByAccountNumberAndUser(requestDto.disbursementAccount(), user);
            loanApplicationEligibilityChecker.validateCanApply(user);

            LoanApplication loanApplication = LoanApplication.submit(
                    user,
                    loanProduct,
                    account,
                    requestDto.requestedAmount(),
                    requestDto.requestedTermMonths(),
                    requestDto.annualIncome(),
                    requestDto.existingDebtAmount()
            );

            LoanApplication savedApplication = loanApplicationRepository.save(loanApplication);
            idempotencyKeyManager.complete(redisKey);

            return LoanApplicationResponseDto.from(savedApplication);
        } catch (RuntimeException e) {
            idempotencyKeyManager.release(redisKey);
            throw e;
        }
    }
}
