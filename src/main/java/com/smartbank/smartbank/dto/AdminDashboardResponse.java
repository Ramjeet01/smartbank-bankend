package com.smartbank.smartbank.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class AdminDashboardResponse {

    private Long totalCustomers;

    private Long totalAccounts;

    private Long activeAccounts;

    private Long totalTransactions;

    private BigDecimal totalBalance;

    private BigDecimal totalDeposits;

    private BigDecimal totalWithdrawals;
}