package com.smartbank.smartbank.controller;

import com.smartbank.smartbank.dto.AdminAccountResponse;
import com.smartbank.smartbank.service.AdminAccountService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/accounts")
@RequiredArgsConstructor
public class AdminAccountController {

    private final AdminAccountService adminAccountService;

    // GET ALL ACCOUNTS
    @GetMapping
    public Page<AdminAccountResponse> getAllAccounts(

            @RequestParam(defaultValue = "") String keyword,

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size

    ) {

        return adminAccountService.getAllAccounts(
                keyword,
                page,
                size
        );
    }

    // UPDATE ACCOUNT STATUS
    @PutMapping("/{accountId}/status")
    public String updateAccountStatus(

            @PathVariable Long accountId,

            @RequestParam String status

    ) {

        adminAccountService.updateAccountStatus(
                accountId,
                status
        );

        return "Account status updated successfully";
    }
}