package com.smartbank.smartbank.repository;

import java.math.BigDecimal;

public interface MonthlyAnalyticsProjection {

    Integer getYear();

    Integer getMonth();

    BigDecimal getTotalDeposits();

    BigDecimal getTotalWithdrawals();
}