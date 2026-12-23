package com.smartbank.smartbank.service;

import com.smartbank.smartbank.dto.AdminAccountResponse;
import com.smartbank.smartbank.entity.BankAccount;
import com.smartbank.smartbank.enums.NotificationType;
import com.smartbank.smartbank.repository.BankAccountRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminAccountService {

    private final BankAccountRepository accountRepository;
    private final NotificationService notificationService;

    @Transactional(readOnly = true)
    public Page<AdminAccountResponse> getAllAccounts(
            String keyword,
            int page,
            int size
    ) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page cannot be negative"
            );
        }

        if (size < 1 || size > 50) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 50"
            );
        }

        String searchKeyword = keyword == null
                ? ""
                : keyword.trim();

        Page<BankAccount> accounts =
                accountRepository.searchAllAccounts(
                        searchKeyword,
                        PageRequest.of(page, size)
                );

        return accounts.map(account ->
                new AdminAccountResponse(
                        account.getId(),
                        account.getAccountNumber(),
                        account.getAccountType(),
                        account.getBalance(),
                        account.getStatus(),
                        account.getCreatedAt(),
                        account.getUser().getFullName(),
                        account.getUser().getEmail()
                )
        );
    }

    @Transactional
    public void updateAccountStatus(
            Long accountId,
            String newStatus
    ) {

        if (newStatus == null) {
            throw new IllegalArgumentException(
                    "Account status is required"
            );
        }

        String status = newStatus.trim().toUpperCase();

        if (!status.equals("ACTIVE") &&
                !status.equals("BLOCKED")) {

            throw new IllegalArgumentException(
                    "Status must be ACTIVE or BLOCKED"
            );
        }

        BankAccount account = accountRepository
                .findByIdForUpdate(accountId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Bank account not found"
                        )
                );

        if (status.equals(account.getStatus())) {
            return;
        }

        account.setStatus(status);

        accountRepository.save(account);

        notificationService.createNotification(
                account.getUser().getEmail(),
                "Account Status Updated",
                "Your bank account " +
                        account.getAccountNumber() +
                        " status has been changed to " +
                        status + ".",
                NotificationType.ACCOUNT_STATUS_CHANGED
        );
    }
}