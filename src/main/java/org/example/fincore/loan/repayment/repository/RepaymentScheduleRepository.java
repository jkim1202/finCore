package org.example.fincore.loan.repayment.repository;

import org.example.fincore.loan.repayment.entity.RepaymentSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepaymentScheduleRepository extends JpaRepository<RepaymentSchedule, Long> {
}
