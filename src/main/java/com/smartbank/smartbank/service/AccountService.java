package com.smartbank.smartbank.service;

import com.smartbank.smartbank.dto.AccountResponse;
import com.smartbank.smartbank.dto.CreateAccountRequest;
import com.smartbank.smartbank.entity.BankAccount;
import com.smartbank.smartbank.entity.User;
import com.smartbank.smartbank.repository.BankAccountRepository;
import com.smartbank.smartbank.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final BankAccountRepository accountRepository;
    private final UserRepository userRepository;

    private final SecureRandom secureRandom = new SecureRandom();


    @Transactional
    public AccountResponse createAccount(
            CreateAccountRequest request,
            String email) {

        // Find customer
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                org.springframework.http.HttpStatus.NOT_FOUND,
                                "Customer not found"
                        )
                );

        // Create account
        BankAccount account = new BankAccount();

        account.setAccountNumber(generateAccountNumber());
        account.setAccountType(request.getAccountType());
        account.setBalance(BigDecimal.ZERO);
        account.setStatus("ACTIVE");
        account.setUser(user);

        // Save account
        BankAccount savedAccount =
                accountRepository.save(account);

        return mapToResponse(savedAccount);
    }

    private String generateAccountNumber() {

        String accountNumber;

        do {
            long number = 100000000000L
                    + secureRandom.nextLong(900000000000L);

            accountNumber = String.valueOf(number);

        } while (
                accountRepository.existsByAccountNumber(accountNumber)
        );

        return accountNumber;
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getMyAccounts(String email) {

        return accountRepository.findByUser_Email(email)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccountDetails(
            Long accountId,
            String email) {

        BankAccount account =
                accountRepository.findByIdAndUser_Email(
                                accountId,
                                email
                        )
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        org.springframework.http.HttpStatus.NOT_FOUND,
                                        "Customer not found"
                                )
                        );

        return mapToResponse(account);
    }

    private AccountResponse mapToResponse(BankAccount account) {

        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getAccountType(),
                account.getBalance(),
                account.getStatus(),
                account.getCreatedAt()
        );
    }
}
