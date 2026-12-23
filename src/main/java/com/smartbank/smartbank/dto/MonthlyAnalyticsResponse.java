
package com.smartbank.smartbank.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class MonthlyAnalyticsResponse {

    private Integer year;

    private Integer month;

    private String monthLabel;

    private BigDecimal deposits;

    private BigDecimal withdrawals;
}
