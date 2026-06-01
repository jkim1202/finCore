package com.project.fincore.domain.loan.execution.application.usecase;

import lombok.RequiredArgsConstructor;
import com.project.fincore.domain.account.domain.service.AccountReader;
import com.project.fincore.domain.account.domain.entity.Account;
import com.project.fincore.domain.account.domain.entity.AccountTransaction;
import com.project.fincore.domain.account.domain.repository.AccountRepository;
import com.project.fincore.domain.account.domain.repository.AccountTransactionRepository;
import com.project.fincore.global.exception.BusinessException;
import com.project.fincore.global.exception.ErrorCode;
import com.project.fincore.global.idempotency.IdempotencyKeyManager;
import com.project.fincore.domain.loan.applicationform.domain.service.LoanApplicationReader;
import com.project.fincore.domain.loan.applicationform.domain.entity.LoanApplication;
import com.project.fincore.domain.loan.execution.presentation.dto.LoanDisbursementResponseDto;
import com.project.fincore.domain.loan.execution.domain.entity.Loan;
import com.project.fincore.domain.loan.execution.domain.repository.LoanRepository;
import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentSchedule;
import com.project.fincore.domain.loan.repayment.domain.repository.RepaymentScheduleRepository;
import com.project.fincore.domain.loan.repayment.domain.service.RepaymentScheduleGenerator;
import com.project.fincore.domain.loan.review.domain.service.LoanReviewReader;
import com.project.fincore.domain.loan.review.domain.entity.LoanReview;
import com.project.fincore.global.security.FinCoreUserDetails;
import com.project.fincore.domain.user.domain.service.UserReader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanDisbursementUseCase {
    private static final String IDEMPOTENCY_NAMESPACE = "loan-disbursement";

    private final UserReader userReader;
    private final IdempotencyKeyManager idempotencyKeyManager;
    private final LoanApplicationReader loanApplicationReader;
    private final LoanReviewReader loanReviewReader;
    private final AccountReader accountReader;
    private final RepaymentScheduleGenerator repaymentScheduleGenerator;
    private final LoanRepository loanRepository;
    private final AccountRepository accountRepository;
    private final AccountTransactionRepository accountTransactionRepository;
    private final RepaymentScheduleRepository repaymentScheduleRepository;

    @Transactional
    public LoanDisbursementResponseDto disburse(
            Long applicationId,
            FinCoreUserDetails userDetails,
            String idempotencyKey
    ) {
        userReader.getActiveAdmin(userDetails);
        String redisKey = idempotencyKeyManager.acquire(IDEMPOTENCY_NAMESPACE, applicationId, idempotencyKey);

        try {
            LoanApplication application = loanApplicationReader.getApprovedForDisbursementWithLock(applicationId);
            if (loanRepository.existsByApplicationId(applicationId)) {
                throw new BusinessException(ErrorCode.LOAN_ALREADY_EXISTS);
            }

            LoanReview review = loanReviewReader.getApprovedByApplicationId(applicationId);
            Account account = accountReader.getActiveForUpdate(application.getDisbursementAccount().getId());

            Loan loan = Loan.createPending(application, review);
            Loan savedLoan = loanRepository.save(loan);

            account.deposit(savedLoan.getPrincipalAmount());
            savedLoan.disburse();

            accountRepository.save(account);
            accountTransactionRepository.save(AccountTransaction.loanDisbursement(
                    account,
                    savedLoan.getPrincipalAmount(),
                    savedLoan.getLoanId(),
                    idempotencyKey
            ));

            List<RepaymentSchedule> schedules = repaymentScheduleGenerator.generate(savedLoan);
            repaymentScheduleRepository.saveAll(schedules);
            idempotencyKeyManager.complete(redisKey);

            return LoanDisbursementResponseDto.of(savedLoan, schedules.size());
        } catch (RuntimeException e) {
            idempotencyKeyManager.release(redisKey);
            throw e;
        }
    }
}
