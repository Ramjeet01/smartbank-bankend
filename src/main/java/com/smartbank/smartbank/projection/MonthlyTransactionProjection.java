
package com.smartbank.smartbank.projection;

import java.math.BigDecimal;

public interface MonthlyTransactionProjection {

    Integer getYear();

    Integer getMonth();

    BigDecimal getDeposits();

    BigDecimal getWithdrawals();
}
