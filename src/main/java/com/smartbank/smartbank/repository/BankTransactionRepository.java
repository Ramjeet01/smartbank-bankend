package com.smartbank.smartbank.repository;

import com.smartbank.smartbank.entity.BankTransaction;
import com.smartbank.smartbank.enums.TransactionType;
import com.smartbank.smartbank.projection.MonthlyTransactionProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface BankTransactionRepository
        extends JpaRepository<BankTransaction, Long> {

    Page<BankTransaction>
    findByAccount_IdAndAccount_User_Email(
            Long accountId,
            String email,
            Pageable pageable
    );

    @Query("""
    SELECT COALESCE(SUM(t.amount), 0)
    FROM BankTransaction t
    WHERE t.account.user.email = :email
    AND t.transactionType = :type
    """)
    BigDecimal getTotalByCustomerAndType(
            @Param("email") String email,
            @Param("type") TransactionType type
    );


    @Query("""
    SELECT
        FUNCTION('YEAR', t.transactionDate) AS year,
        FUNCTION('MONTH', t.transactionDate) AS month,

        SUM(
            CASE
                WHEN t.transactionType =
                com.smartbank.smartbank.enums.TransactionType.DEPOSIT
                THEN t.amount
                ELSE 0
            END
        ) AS totalDeposits,

        SUM(
            CASE
                WHEN t.transactionType =
                com.smartbank.smartbank.enums.TransactionType.WITHDRAWAL
                THEN t.amount
                ELSE 0
            END
        ) AS totalWithdrawals

    FROM BankTransaction t

    WHERE t.account.user.email = :email
    AND t.transactionDate >= :startDate

    GROUP BY
        FUNCTION('YEAR', t.transactionDate),
        FUNCTION('MONTH', t.transactionDate)

    ORDER BY
        FUNCTION('YEAR', t.transactionDate),
        FUNCTION('MONTH', t.transactionDate)
""")
    List<MonthlyAnalyticsProjection> getMonthlyAnalytics(
            @Param("email") String email,
            @Param("startDate") LocalDateTime startDate
    );

    // ADMIN DASHBOARD

    @Query("""
    SELECT COALESCE(SUM(t.amount), 0)
    FROM BankTransaction t
    WHERE t.transactionType = :type
    """)
    BigDecimal getTotalByType(
            @Param("type") TransactionType type
    );


    @Query("""
    SELECT t FROM BankTransaction t
    JOIN t.account a
    JOIN a.user u
    WHERE
        LOWER(t.referenceNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(COALESCE(t.transferReference, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(a.accountNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
    ORDER BY t.transactionDate DESC
    """)
    Page<BankTransaction> searchAllTransactions(
            @Param("keyword") String keyword,
            Pageable pageable
    );


}