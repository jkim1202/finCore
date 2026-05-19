package org.example.fincore.loan.disbursement.usecase;

import lombok.RequiredArgsConstructor;
import org.example.fincore.account.component.AccountReader;
import org.example.fincore.account.entity.Account;
import org.example.fincore.account.entity.AccountTransaction;
import org.example.fincore.account.repository.AccountRepository;
import org.example.fincore.account.repository.AccountTransactionRepository;
import org.example.fincore.common.exception.BusinessException;
import org.example.fincore.common.exception.ErrorCode;
import org.example.fincore.common.idempotency.IdempotencyKeyManager;
import org.example.fincore.loan.application.component.LoanApplicationReader;
import org.example.fincore.loan.application.entity.LoanApplication;
import org.example.fincore.loan.disbursement.dto.LoanDisbursementResponseDto;
import org.example.fincore.loan.entity.Loan;
import org.example.fincore.loan.repository.LoanRepository;
import org.example.fincore.loan.repayment.entity.RepaymentSchedule;
import org.example.fincore.loan.repayment.repository.RepaymentScheduleRepository;
import org.example.fincore.loan.repayment.service.RepaymentScheduleGenerator;
import org.example.fincore.loan.review.component.LoanReviewReader;
import org.example.fincore.loan.review.entity.LoanReview;
import org.example.fincore.security.FinCoreUserDetails;
import org.example.fincore.user.component.UserReader;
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
