
package com.smartbank.smartbank.controller;

import com.smartbank.smartbank.dto.AdminTransactionResponse;
import com.smartbank.smartbank.service.AdminTransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/transactions")
@RequiredArgsConstructor
public class AdminTransactionController {

    private final AdminTransactionService transactionService;

    @GetMapping
    public Page<AdminTransactionResponse> getAllTransactions(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return transactionService.getAllTransactions(
                keyword,
                page,
                size
        );
    }
}
