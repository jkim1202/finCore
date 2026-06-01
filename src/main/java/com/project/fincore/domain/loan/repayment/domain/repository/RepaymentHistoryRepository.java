package com.project.fincore.domain.loan.repayment.domain.repository;

import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepaymentHistoryRepository extends JpaRepository<RepaymentHistory, Long> {
}
