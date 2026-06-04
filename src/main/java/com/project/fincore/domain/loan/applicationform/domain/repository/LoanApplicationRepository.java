package com.project.fincore.domain.loan.applicationform.domain.repository;

import jakarta.persistence.LockModeType;
import com.project.fincore.domain.loan.applicationform.domain.entity.LoanApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
// 인터페이스, 구현체 분리 필요
public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select la from LoanApplication la
            join fetch la.user
            join fetch la.loanProduct
            join fetch la.disbursementAccount
            where la.applicationId = :applicationId
            """)
    // WithDetails라는 표현이 필요한가?
    Optional<LoanApplication> findByIdForUpdateWithDetails(@Param("applicationId") Long applicationId);
}
