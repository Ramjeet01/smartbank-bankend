package com.smartbank.smartbank.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class DashboardSummaryResponse {

    private BigDecimal totalBalance;
    private Long totalAccounts;
    private Long activeAccounts;

    private BigDecimal totalDeposits;
    private BigDecimal totalWithdrawals;

    private BigDecimal transfersSent;
    private BigDecimal transfersReceived;
}