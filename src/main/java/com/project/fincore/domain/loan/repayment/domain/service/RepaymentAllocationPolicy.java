package com.project.fincore.domain.loan.repayment.domain.service;

import com.project.fincore.global.exception.BusinessException;
import com.project.fincore.global.exception.ErrorCode;
import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentSchedule;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class RepaymentAllocationPolicy {
    public RepaymentAllocation allocate(RepaymentSchedule schedule, BigDecimal paymentAmount) {
        if (paymentAmount == null || paymentAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ErrorCode.REPAYMENT_INVALID_AMOUNT);
        }
        if (paymentAmount.compareTo(schedule.getRemainingAmount()) > 0) {
            throw new BusinessException(ErrorCode.REPAYMENT_INVALID_AMOUNT);
        }

        BigDecimal alreadyPaid = schedule.getPaidTotal();
        BigDecimal remainingLateInterest = remainingComponent(schedule.getLateInterestDue(), alreadyPaid);
        alreadyPaid = alreadyPaid.subtract(schedule.getLateInterestDue().min(alreadyPaid));

        BigDecimal remainingInterest = remainingComponent(schedule.getInterestDue(), alreadyPaid);
        alreadyPaid = alreadyPaid.subtract(schedule.getInterestDue().min(alreadyPaid));

        BigDecimal remainingPrincipal = remainingComponent(schedule.getPrincipalDue(), alreadyPaid);

        BigDecimal remainingPayment = paymentAmount;
        BigDecimal lateInterestPaid = remainingPayment.min(remainingLateInterest);
        remainingPayment = remainingPayment.subtract(lateInterestPaid);

        BigDecimal interestPaid = remainingPayment.min(remainingInterest);
        remainingPayment = remainingPayment.subtract(interestPaid);

        BigDecimal principalPaid = remainingPayment.min(remainingPrincipal);

        return new RepaymentAllocation(
                principalPaid,
                interestPaid,
                lateInterestPaid
        );
    }

    private BigDecimal remainingComponent(BigDecimal componentDue, BigDecimal paidAlreadyAllocatedToThisOrLaterComponent) {
        BigDecimal paidForComponent = componentDue.min(paidAlreadyAllocatedToThisOrLaterComponent);
        return componentDue.subtract(paidForComponent);
    }
}
