package com.project.fincore.domain.loan.repayment.application.usecase;

import lombok.RequiredArgsConstructor;
import com.project.fincore.domain.account.domain.service.AccountReader;
import com.project.fincore.domain.account.domain.entity.Account;
import com.project.fincore.domain.account.domain.entity.AccountTransaction;
import com.project.fincore.domain.account.domain.repository.AccountRepository;
import com.project.fincore.domain.account.domain.repository.AccountTransactionRepository;
import com.project.fincore.global.idempotency.IdempotencyKeyManager;
import com.project.fincore.domain.loan.execution.domain.service.LoanReader;
import com.project.fincore.domain.loan.execution.domain.entity.Loan;
import com.project.fincore.domain.loan.repayment.domain.service.RepaymentScheduleReader;
import com.project.fincore.domain.loan.repayment.presentation.dto.LoanRepaymentRequestDto;
import com.project.fincore.domain.loan.repayment.presentation.dto.LoanRepaymentResponseDto;
import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentHistory;
import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentSchedule;
import com.project.fincore.domain.loan.repayment.domain.repository.RepaymentHistoryRepository;
import com.project.fincore.domain.loan.repayment.domain.repository.RepaymentScheduleRepository;
import com.project.fincore.domain.loan.repayment.domain.service.RepaymentAllocation;
import com.project.fincore.domain.loan.repayment.domain.service.RepaymentAllocationPolicy;
import com.project.fincore.domain.loan.execution.domain.repository.LoanRepository;
import com.project.fincore.global.security.FinCoreUserDetails;
import com.project.fincore.domain.user.domain.service.UserReader;
import com.project.fincore.domain.user.domain.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LoanRepaymentUseCase {
    private static final String IDEMPOTENCY_NAMESPACE = "loan-repayment";

    private final UserReader userReader;
    private final IdempotencyKeyManager idempotencyKeyManager;
    private final LoanReader loanReader;
    private final RepaymentScheduleReader repaymentScheduleReader;
    private final AccountReader accountReader;
    private final RepaymentAllocationPolicy repaymentAllocationPolicy;
    private final LoanRepository loanRepository;
    private final AccountRepository accountRepository;
    private final RepaymentScheduleRepository repaymentScheduleRepository;
    private final RepaymentHistoryRepository repaymentHistoryRepository;
    private final AccountTransactionRepository accountTransactionRepository;

    @Transactional
    public LoanRepaymentResponseDto repay(
            Long loanId,
            FinCoreUserDetails userDetails,
            LoanRepaymentRequestDto request,
            String idempotencyKey
    ) {
        User user = userReader.getActiveUser(userDetails);
        String redisKey = idempotencyKeyManager.acquire(IDEMPOTENCY_NAMESPACE, loanId, idempotencyKey);

        try {
            Loan loan = loanReader.getRepayableOwnedForUpdate(loanId, user);
            RepaymentSchedule schedule = repaymentScheduleReader.getPayableForUpdate(loanId, request.scheduleId());
            Account account = accountReader.getActiveOwnedForUpdate(request.accountId(), user);
            RepaymentAllocation allocation = repaymentAllocationPolicy.allocate(schedule, request.paymentAmount());
            RepaymentHistory repaymentHistory = RepaymentHistory.regular(
                    loan,
                    schedule,
                    account,
                    request.paymentAmount(),
                    allocation.principalPaid(),
                    allocation.interestPaid(),
                    allocation.lateInterestPaid()
            );

            account.withdraw(request.paymentAmount());
            schedule.pay(request.paymentAmount());
            loan.repayPrincipal(allocation.principalPaid());

            repaymentHistory = repaymentHistoryRepository.save(repaymentHistory);

            accountTransactionRepository.save(AccountTransaction.loanRepayment(
                    account,
                    request.paymentAmount(),
                    repaymentHistory.getRepaymentId(),
                    idempotencyKey
            ));

            accountRepository.save(account);
            loanRepository.save(loan);
            repaymentScheduleRepository.save(schedule);
            idempotencyKeyManager.complete(redisKey);

            return LoanRepaymentResponseDto.from(loan, schedule, repaymentHistory);
        } catch (RuntimeException e) {
            idempotencyKeyManager.release(redisKey);
            throw e;
        }
    }
}
