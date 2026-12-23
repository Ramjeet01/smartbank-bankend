package com.smartbank.smartbank.service;

import com.smartbank.smartbank.dto.MoneyRequest;
import com.smartbank.smartbank.dto.TransactionResponse;
import com.smartbank.smartbank.dto.TransferRequest;
import com.smartbank.smartbank.entity.BankAccount;
import com.smartbank.smartbank.entity.BankTransaction;
import com.smartbank.smartbank.enums.NotificationType;
import com.smartbank.smartbank.enums.TransactionType;
import com.smartbank.smartbank.repository.BankAccountRepository;
import com.smartbank.smartbank.repository.BankTransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class TransactionService {

    private final BankAccountRepository accountRepository;
    private final BankTransactionRepository transactionRepository;
    private final NotificationService notificationService;
    public TransactionService(
            BankAccountRepository accountRepository,
            BankTransactionRepository transactionRepository,
            NotificationService notificationService) {

        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.notificationService = notificationService;
    }

    // DEPOSIT
    @Transactional
    public TransactionResponse deposit(
            Long accountId,
            MoneyRequest request,
            String email) {

        BankAccount account = getOwnedAccount(accountId, email);

        validateAccount(account);
        validateAmount(request.getAmount());

        BigDecimal newBalance =
                account.getBalance().add(request.getAmount());

        account.setBalance(newBalance);

        BankTransaction transaction = createTransaction(
                account,
                request.getAmount(),
                newBalance,
                TransactionType.DEPOSIT,
                "Money deposited"
        );

        accountRepository.save(account);

        notificationService.createNotification(
                email,
                "Money Deposited",
                "₹" + request.getAmount().toPlainString()
                        + " deposited successfully into account "
                        + account.getAccountNumber(),
                NotificationType.DEPOSIT
        );

        return mapToResponse(
                transactionRepository.save(transaction)
        );
    }

    // WITHDRAWAL
    @Transactional
    public TransactionResponse withdraw(
            Long accountId,
            MoneyRequest request,
            String email) {

        BankAccount account = getOwnedAccount(accountId, email);

        validateAccount(account);
        validateAmount(request.getAmount());

        if (account.getBalance().compareTo(request.getAmount()) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Insufficient account balance"
            );
        }

        BigDecimal newBalance =
                account.getBalance().subtract(request.getAmount());

        account.setBalance(newBalance);

        BankTransaction transaction = createTransaction(
                account,
                request.getAmount(),
                newBalance,
                TransactionType.WITHDRAWAL,
                "Money withdrawn"
        );

        accountRepository.save(account);

        notificationService.createNotification(
                email,
                "Money Withdrawn",
                "₹" + request.getAmount().toPlainString()
                        + " withdrawn successfully from account "
                        + account.getAccountNumber(),
                NotificationType.WITHDRAWAL
        );

        return mapToResponse(
                transactionRepository.save(transaction)
        );
    }

    // FUND TRANSFER
    @Transactional
    public String transfer(
            TransferRequest request,
            String email) {

        Long senderId;

        try {
            senderId = Long.parseLong(request.getSenderAccountId());
        } catch (NumberFormatException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sender account ID"
            );
        }

        Long receiverId = accountRepository
                .findIdByAccountNumber(
                        request.getReceiverAccountNumber()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Receiver account not found"
                ));

        if (senderId.equals(receiverId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot transfer to the same account"
            );
        }

        // Lock accounts in consistent ID order to reduce deadlocks.
        BankAccount first;
        BankAccount second;

        if (senderId < receiverId) {
            first = getLockedAccount(senderId);
            second = getLockedAccount(receiverId);
        } else {
            first = getLockedAccount(receiverId);
            second = getLockedAccount(senderId);
        }

        BankAccount sender =
                senderId.equals(first.getId()) ? first : second;

        BankAccount receiver =
                receiverId.equals(first.getId()) ? first : second;

        if (!sender.getUser().getEmail().equals(email)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Sender account not found"
            );
        }

        validateAccount(sender);
        validateAccount(receiver);
        validateAmount(request.getAmount());

        if (sender.getBalance().compareTo(request.getAmount()) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Insufficient account balance"
            );
        }

        String transferReference = UUID.randomUUID().toString();

        BigDecimal senderBalance =
                sender.getBalance().subtract(request.getAmount());

        BigDecimal receiverBalance =
                receiver.getBalance().add(request.getAmount());

        sender.setBalance(senderBalance);
        receiver.setBalance(receiverBalance);

        BankTransaction outgoing = createTransaction(
                sender,
                request.getAmount(),
                senderBalance,
                TransactionType.TRANSFER_OUT,
                "Money transferred"
        );

        BankTransaction incoming = createTransaction(
                receiver,
                request.getAmount(),
                receiverBalance,
                TransactionType.TRANSFER_IN,
                "Money received"
        );

        outgoing.setTransferReference(transferReference);
        incoming.setTransferReference(transferReference);

        // All changes commit together.
        accountRepository.save(sender);
        accountRepository.save(receiver);

        transactionRepository.save(outgoing);
        transactionRepository.save(incoming);

        // Notify sender
        notificationService.createNotification(
                sender.getUser().getEmail(),
                "Money Transfer Successful",
                "₹" + request.getAmount().toPlainString()
                        + " transferred successfully to account "
                        + receiver.getAccountNumber(),
                NotificationType.TRANSFER_SENT
        );

        // Notify receiver
        notificationService.createNotification(
                receiver.getUser().getEmail(),
                "Money Received",
                "₹" + request.getAmount().toPlainString()
                        + " received from account "
                        + sender.getAccountNumber(),
                NotificationType.TRANSFER_RECEIVED
        );

        return transferReference;
    }

    // TRANSACTION HISTORY
    @Transactional(readOnly = true)
    public Page<TransactionResponse> getTransactionHistory(
            Long accountId,
            String email,
            int page,
            int size,
            String sortBy,
            String direction
    ) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative"
            );
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        // Allow only known transaction fields for sorting.
        if (!sortBy.equals("transactionDate")
                && !sortBy.equals("amount")) {
            throw new IllegalArgumentException(
                    "Invalid sorting field"
            );
        }

        Sort.Direction sortDirection =
                Sort.Direction.fromString(direction);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        return transactionRepository
                .findByAccount_IdAndAccount_User_Email(
                        accountId,
                        email,
                        pageable
                )
                .map(this::mapToResponse);
    }

    private BankAccount getOwnedAccount(
            Long accountId,
            String email) {

        BankAccount account = getLockedAccount(accountId);

        if (!account.getUser().getEmail().equals(email)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Account not found"
            );
        }

        return account;
    }

    private BankAccount getLockedAccount(Long accountId) {

        return accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Account not found"
                ));
    }

    private void validateAccount(BankAccount account) {

        if (!"ACTIVE".equals(account.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Account is not active"
            );
        }
    }

    private void validateAmount(BigDecimal amount) {

        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0
                || amount.scale() > 2
                || amount.precision() > 19
                || amount.precision() - amount.scale() > 17) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid transaction amount"
            );
        }
    }

    private BankTransaction createTransaction(
            BankAccount account,
            BigDecimal amount,
            BigDecimal balanceAfter,
            TransactionType type,
            String description) {

        BankTransaction transaction = new BankTransaction();

        transaction.setReferenceNumber(
                UUID.randomUUID().toString()
        );

        transaction.setTransferReference(
                UUID.randomUUID().toString()
        );

        transaction.setAccount(account);
        transaction.setAmount(amount);
        transaction.setBalanceAfter(balanceAfter);
        transaction.setTransactionType(type);
        transaction.setDescription(description);

        return transaction;
    }

    private TransactionResponse mapToResponse(
            BankTransaction transaction) {

        return new TransactionResponse(
                transaction.getId(),
                transaction.getReferenceNumber(),
                transaction.getTransferReference(),
                transaction.getTransactionType(),
                transaction.getAmount(),
                transaction.getBalanceAfter(),
                transaction.getDescription(),
                transaction.getTransactionDate()
        );
    }
}

