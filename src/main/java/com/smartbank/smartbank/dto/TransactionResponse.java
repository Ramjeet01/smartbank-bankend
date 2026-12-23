package com.smartbank.smartbank.dto;
import com.smartbank.smartbank.enums.TransactionType;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class TransactionResponse {

    private Long id;
    private String referenceNumber;
    private String transferReference;
    private TransactionType transactionType;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private String description;
    private LocalDateTime transactionDate;

    public TransactionResponse(
            Long id,
            String referenceNumber,
            String transferReference,
            TransactionType transactionType,
            BigDecimal amount,
            BigDecimal balanceAfter,
            String description,
            LocalDateTime transactionDate) {

        this.id = id;
        this.referenceNumber = referenceNumber;
        this.transferReference = transferReference;
        this.transactionType = transactionType;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.description = description;
        this.transactionDate = transactionDate;
    }


}

