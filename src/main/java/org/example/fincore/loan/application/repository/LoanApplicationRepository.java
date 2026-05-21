package org.example.fincore.loan.application.repository;

import jakarta.persistence.LockModeType;
import org.example.fincore.loan.application.entity.LoanApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select la from LoanApplication la
            join fetch la.user
            join fetch la.loanProduct
            join fetch la.disbursementAccount
            where la.application_id = :applicationId
            """)
    Optional<LoanApplication> findByIdForUpdateWithDetails(@Param("applicationId") Long applicationId);
}
