package org.example.fincore.loan.repayment.repository;

import org.example.fincore.loan.repayment.entity.RepaymentHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepaymentHistoryRepository extends JpaRepository<RepaymentHistory, Long> {
}
