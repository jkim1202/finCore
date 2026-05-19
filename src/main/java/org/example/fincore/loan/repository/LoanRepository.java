package org.example.fincore.loan.repository;

import org.example.fincore.loan.entity.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    @Query("select count(l) > 0 from Loan l where l.application.application_id = :applicationId")
    boolean existsByApplicationId(@Param("applicationId") Long applicationId);
}
