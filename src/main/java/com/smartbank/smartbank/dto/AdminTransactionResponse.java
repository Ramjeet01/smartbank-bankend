
package com.smartbank.smartbank.dto;

import com.smartbank.smartbank.enums.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class AdminTransactionResponse {

    private Long id;
    private String referenceNumber;
    private String transferReference;
    private TransactionType transactionType;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private String description;
    private LocalDateTime transactionDate;

    private String accountNumber;
    private String customerName;
    private String customerEmail;
}
