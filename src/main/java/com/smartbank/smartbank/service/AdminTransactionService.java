
package com.smartbank.smartbank.service;

import com.smartbank.smartbank.dto.AdminTransactionResponse;
import com.smartbank.smartbank.entity.BankTransaction;
import com.smartbank.smartbank.repository.BankTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminTransactionService {

    private final BankTransactionRepository transactionRepository;

    public Page<AdminTransactionResponse> getAllTransactions(
            String keyword,
            int page,
            int size
    ) {

        if (page < 0) {
            throw new IllegalArgumentException("Page cannot be negative");
        }

        if (size < 1 || size > 50) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 50"
            );
        }

        String searchKeyword = keyword == null ? "" : keyword.trim();

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "transactionDate")
        );

        return transactionRepository
                .searchAllTransactions(searchKeyword, pageable)
                .map(this::mapToResponse);
    }

    private AdminTransactionResponse mapToResponse(BankTransaction transaction) {

        return new AdminTransactionResponse(
                transaction.getId(),
                transaction.getReferenceNumber(),
                transaction.getTransferReference(),
                transaction.getTransactionType(),
                transaction.getAmount(),
                transaction.getBalanceAfter(),
                transaction.getDescription(),
                transaction.getTransactionDate(),
                transaction.getAccount().getAccountNumber(),
                transaction.getAccount().getUser().getFullName(),
                transaction.getAccount().getUser().getEmail()
        );
    }
}
