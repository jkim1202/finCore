package org.example.fincore.loan.repayment.usecase;

import lombok.RequiredArgsConstructor;
import org.example.fincore.account.component.AccountReader;
import org.example.fincore.account.entity.Account;
import org.example.fincore.account.entity.AccountTransaction;
import org.example.fincore.account.repository.AccountRepository;
import org.example.fincore.account.repository.AccountTransactionRepository;
import org.example.fincore.common.idempotency.IdempotencyKeyManager;
import org.example.fincore.loan.component.LoanReader;
import org.example.fincore.loan.entity.Loan;
import org.example.fincore.loan.repayment.component.RepaymentScheduleReader;
import org.example.fincore.loan.repayment.dto.LoanRepaymentRequestDto;
import org.example.fincore.loan.repayment.dto.LoanRepaymentResponseDto;
import org.example.fincore.loan.repayment.entity.RepaymentHistory;
import org.example.fincore.loan.repayment.entity.RepaymentSchedule;
import org.example.fincore.loan.repayment.repository.RepaymentHistoryRepository;
import org.example.fincore.loan.repayment.repository.RepaymentScheduleRepository;
import org.example.fincore.loan.repayment.service.RepaymentAllocation;
import org.example.fincore.loan.repayment.service.RepaymentAllocationPolicy;
import org.example.fincore.loan.repository.LoanRepository;
import org.example.fincore.security.FinCoreUserDetails;
import org.example.fincore.user.component.UserReader;
import org.example.fincore.user.entity.User;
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
