package com.project.fincore.domain.account.domain.repository;

import com.project.fincore.domain.account.domain.entity.AccountNumberSequence;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountNumberSequenceRepository extends JpaRepository<AccountNumberSequence, Long> {
}
