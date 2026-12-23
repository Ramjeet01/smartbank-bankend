package com.smartbank.smartbank.controller;

import com.smartbank.smartbank.dto.AccountResponse;
import com.smartbank.smartbank.dto.CreateAccountRequest;
import com.smartbank.smartbank.service.AccountService;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    // Create bank account
    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(
            @Valid @RequestBody CreateAccountRequest request,
            Authentication authentication) {

        AccountResponse response =
                accountService.createAccount(
                        request,
                        authentication.getName()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get all accounts of logged-in customer
    @GetMapping("/me")
    public ResponseEntity<List<AccountResponse>> getMyAccounts(
            Authentication authentication) {

        List<AccountResponse> accounts =
                accountService.getMyAccounts(
                        authentication.getName()
                );

        return ResponseEntity.ok(accounts);
    }

    // Get particular account details
    @GetMapping("/{accountId}")
    public ResponseEntity<AccountResponse> getAccountDetails(
            @PathVariable Long accountId,
            Authentication authentication) {

        AccountResponse response =
                accountService.getAccountDetails(
                        accountId,
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }
}
