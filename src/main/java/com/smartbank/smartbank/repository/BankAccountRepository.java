package com.smartbank.smartbank.repository;

import com.smartbank.smartbank.entity.BankAccount;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {

    boolean existsByAccountNumber(String accountNumber);

    List<BankAccount> findByUser_Email(String email);

    Optional<BankAccount> findByIdAndUser_Email(Long id, String email);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM BankAccount a WHERE a.id = :id")
    Optional<BankAccount> findByIdForUpdate(
            @Param("id") Long id
    );

    Optional<BankAccount> findByAccountNumber(String accountNumber);

    @Query("SELECT a.id FROM BankAccount a WHERE a.accountNumber = :number")
    Optional<Long> findIdByAccountNumber(
            @Param("number") String number
    );

    @Query("""
    SELECT COALESCE(SUM(a.balance), 0)
    FROM BankAccount a
    WHERE a.user.email = :email
    AND a.status = 'ACTIVE'
    """)
    BigDecimal getTotalActiveBalance(@Param("email") String email);


    @Query("""
    SELECT COUNT(a)
    FROM BankAccount a
    WHERE a.user.email = :email
    """)
    Long countCustomerAccounts(@Param("email") String email);


    @Query("""
    SELECT COUNT(a)
    FROM BankAccount a
    WHERE a.user.email = :email
    AND a.status = 'ACTIVE'
    """)
    Long countActiveCustomerAccounts(@Param("email") String email);

    // ADMIN DASHBOARD

    @Query("""
    SELECT COUNT(a)
    FROM BankAccount a
    """)
    Long getTotalAccounts();

    @Query("""
    SELECT COUNT(a)
    FROM BankAccount a
    WHERE a.status = 'ACTIVE'
    """)
    Long getTotalActiveAccounts();

    @Query("""
    SELECT COALESCE(SUM(a.balance), 0)
    FROM BankAccount a
    WHERE a.status = 'ACTIVE'
    """)
    BigDecimal getTotalBankBalance();


    @Query("""
    SELECT a
    FROM BankAccount a
    WHERE
        LOWER(a.accountNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(a.user.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(a.user.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
    ORDER BY a.createdAt DESC
    """)
    Page<BankAccount> searchAllAccounts(
            @Param("keyword") String keyword,
            Pageable pageable
    );


}
