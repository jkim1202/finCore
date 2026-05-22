package org.example.fincore.loan.repayment.repository;

import jakarta.persistence.LockModeType;
import org.example.fincore.loan.repayment.entity.RepaymentSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RepaymentScheduleRepository extends JpaRepository<RepaymentSchedule, Long> {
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
}
