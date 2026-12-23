package com.smartbank.smartbank.controller;

import com.smartbank.smartbank.dto.MoneyRequest;
import com.smartbank.smartbank.dto.TransactionResponse;
import com.smartbank.smartbank.dto.TransferRequest;
import com.smartbank.smartbank.service.TransactionService;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;


    // Deposit
    @PostMapping("/deposit/{accountId}")
    public ResponseEntity<TransactionResponse> deposit(
            @PathVariable Long accountId,
            @Valid @RequestBody MoneyRequest request,
            Authentication authentication) {

        TransactionResponse response =
                transactionService.deposit(
                        accountId,
                        request,
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }

    // Withdraw
    @PostMapping("/withdraw/{accountId}")
    public ResponseEntity<TransactionResponse> withdraw(
            @PathVariable Long accountId,
            @Valid @RequestBody MoneyRequest request,
            Authentication authentication) {

        TransactionResponse response =
                transactionService.withdraw(
                        accountId,
                        request,
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }

    // Transfer
    @PostMapping("/transfer")
    public ResponseEntity<String> transfer(
            @Valid @RequestBody TransferRequest request,
            Authentication authentication) {

        String reference =
                transactionService.transfer(
                        request,
                        authentication.getName()
                );

        return ResponseEntity.ok(
                "Transfer successful. Reference: " + reference
        );
    }

    // Transaction history
    @GetMapping("/history/{accountId}")
    public Page<TransactionResponse> getTransactionHistory(
            @PathVariable Long accountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "transactionDate") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction,
            Authentication authentication
    ) {

        return transactionService.getTransactionHistory(
                accountId,
                authentication.getName(),
                page,
                size,
                sortBy,
                direction
        );
    }
}

