package com.project.fincore.domain.loan.repayment.domain.repository;

import jakarta.persistence.LockModeType;
import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RepaymentScheduleRepository extends JpaRepository<RepaymentSchedule, Long> {
    List<RepaymentSchedule> findAllByLoanLoanIdOrderByInstallmentNoAsc(Long loanId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select rs from RepaymentSchedule rs
            where rs.scheduleId = :scheduleId
            and rs.loan.loanId = :loanId
            """)
    Optional<RepaymentSchedule> findByLoanIdAndScheduleIdForUpdate(
            @Param("loanId") Long loanId,
            @Param("scheduleId") Long scheduleId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select rs from RepaymentSchedule rs
            join fetch rs.loan l
            where rs.dueDate < :today
            and rs.status in (
                com.project.fincore.domain.loan.repayment.domain.entity.RepaymentScheduleStatus.PENDING,
                com.project.fincore.domain.loan.repayment.domain.entity.RepaymentScheduleStatus.PARTIALLY_PAID,
                com.project.fincore.domain.loan.repayment.domain.entity.RepaymentScheduleStatus.OVERDUE
            )
            """)
    List<RepaymentSchedule> findOverdueCandidatesForUpdate(@Param("today") LocalDate today);
}
