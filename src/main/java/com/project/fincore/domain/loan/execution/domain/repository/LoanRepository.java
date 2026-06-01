package com.project.fincore.domain.loan.execution.domain.repository;

import jakarta.persistence.LockModeType;
import com.project.fincore.domain.loan.execution.domain.entity.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    @Query("select count(l) > 0 from Loan l where l.application.application_id = :applicationId")
    boolean existsByApplicationId(@Param("applicationId") Long applicationId);

    @Query("""
            select l from Loan l
            join fetch l.user
            where l.loanId = :loanId
            """)
    Optional<Loan> findByIdWithUser(@Param("loanId") Long loanId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select l from Loan l
            join fetch l.user
            where l.loanId = :loanId
            """)
    Optional<Loan> findByIdForUpdateWithUser(@Param("loanId") Long loanId);
}
