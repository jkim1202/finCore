package org.example.fincore.loan.repository;

import jakarta.persistence.LockModeType;
import org.example.fincore.loan.entity.Loan;
import org.example.fincore.loan.entity.LoanStatus;
import org.example.fincore.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.Optional;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    boolean existsByUserAndStatusIn(User user, Collection<LoanStatus> statuses);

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
