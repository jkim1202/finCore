package org.example.fincore.account.repository;

import jakarta.persistence.LockModeType;
import org.example.fincore.account.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a where a.id = :accountId")
    Optional<Account> findByIdForUpdate(@Param("accountId") Long accountId);

    Optional<Account> findByAccountNumber(String accountNumber);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            update accounts
            set balance = balance - :amount
            where id = :accountId
            and user_id = :userId
            and account_status = 'ACTIVE'
            and balance >= :amount
            """, nativeQuery = true)
    int withdrawIfEnoughBalance(
            @Param("accountId") Long accountId,
            @Param("userId") Long userId,
            @Param("amount") BigDecimal amount
    );
}
