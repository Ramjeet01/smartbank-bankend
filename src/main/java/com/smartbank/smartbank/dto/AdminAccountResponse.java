package com.smartbank.smartbank.dto;

import com.smartbank.smartbank.enums.AccountType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class AdminAccountResponse {

    private Long id;
    private String accountNumber;
    private AccountType accountType;
    private BigDecimal balance;
    private String status;
    private LocalDateTime createdAt;

    private String customerName;
    private String customerEmail;
}