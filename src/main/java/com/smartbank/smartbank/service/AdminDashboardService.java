package com.smartbank.smartbank.service;

import com.smartbank.smartbank.dto.AdminDashboardResponse;
import com.smartbank.smartbank.enums.TransactionType;
import com.smartbank.smartbank.repository.BankAccountRepository;
import com.smartbank.smartbank.repository.BankTransactionRepository;
import com.smartbank.smartbank.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private final UserRepository userRepository;
    private final BankAccountRepository accountRepository;
    private final BankTransactionRepository transactionRepository;

    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboardStats() {

        Long totalCustomers = userRepository.count();

        Long totalAccounts =
                accountRepository.getTotalAccounts();

        Long activeAccounts =
                accountRepository.getTotalActiveAccounts();

        Long totalTransactions =
                transactionRepository.count();

        var totalBalance =
                accountRepository.getTotalBankBalance();

        var totalDeposits =
                transactionRepository.getTotalByType(
                        TransactionType.DEPOSIT
                );

        var totalWithdrawals =
                transactionRepository.getTotalByType(
                        TransactionType.WITHDRAWAL
                );

        return new AdminDashboardResponse(
                totalCustomers,
                totalAccounts,
                activeAccounts,
                totalTransactions,
                totalBalance,
                totalDeposits,
                totalWithdrawals
        );
    }
}