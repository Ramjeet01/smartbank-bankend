
package com.smartbank.smartbank.service;

import com.smartbank.smartbank.dto.DashboardSummaryResponse;
import com.smartbank.smartbank.dto.MonthlyAnalyticsResponse;
import com.smartbank.smartbank.enums.TransactionType;
import com.smartbank.smartbank.repository.BankAccountRepository;
import com.smartbank.smartbank.repository.BankTransactionRepository;
import com.smartbank.smartbank.repository.MonthlyAnalyticsProjection;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final BankAccountRepository accountRepository;
    private final BankTransactionRepository transactionRepository;

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getDashboardSummary(String email) {

        BigDecimal totalBalance =
                accountRepository.getTotalActiveBalance(email);

        Long totalAccounts =
                accountRepository.countCustomerAccounts(email);

        Long activeAccounts =
                accountRepository.countActiveCustomerAccounts(email);

        BigDecimal totalDeposits = getTransactionTotal(
                email, TransactionType.DEPOSIT
        );

        BigDecimal totalWithdrawals = getTransactionTotal(
                email, TransactionType.WITHDRAWAL
        );

        BigDecimal transfersSent = getTransactionTotal(
                email, TransactionType.TRANSFER_OUT
        );

        BigDecimal transfersReceived = getTransactionTotal(
                email, TransactionType.TRANSFER_IN
        );

        return new DashboardSummaryResponse(
                totalBalance != null ? totalBalance : BigDecimal.ZERO,
                totalAccounts,
                activeAccounts,
                totalDeposits,
                totalWithdrawals,
                transfersSent,
                transfersReceived
        );
    }

    private BigDecimal getTransactionTotal(
            String email,
            TransactionType type) {

        BigDecimal total =
                transactionRepository.getTotalByCustomerAndType(email, type);

        return total != null ? total : BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public List<MonthlyAnalyticsResponse> getMonthlyAnalytics(String email) {

        LocalDateTime startDate = LocalDate.now()
                .minusMonths(5)
                .withDayOfMonth(1)
                .atStartOfDay();

        List<MonthlyAnalyticsProjection> analytics =
                transactionRepository.getMonthlyAnalytics(email, startDate);

        Map<String, MonthlyAnalyticsProjection> analyticsMap =
                analytics.stream().collect(Collectors.toMap(
                        item -> item.getYear() + "-" + item.getMonth(),
                        item -> item
                ));

        List<MonthlyAnalyticsResponse> result = new ArrayList<>();

        LocalDate currentMonth = LocalDate.now()
                .withDayOfMonth(1);

        for (int i = 5; i >= 0; i--) {

            LocalDate monthDate = currentMonth.minusMonths(i);

            String key = monthDate.getYear() + "-"
                    + monthDate.getMonthValue();

            MonthlyAnalyticsProjection data = analyticsMap.get(key);

            result.add(new MonthlyAnalyticsResponse(
                    monthDate.getYear(),
                    monthDate.getMonthValue(),
                    monthDate.getMonth()
                            .getDisplayName(
                                    java.time.format.TextStyle.SHORT,
                                    java.util.Locale.ENGLISH
                            ),
                    data != null ? data.getTotalDeposits() : BigDecimal.ZERO,
                    data != null ? data.getTotalWithdrawals() : BigDecimal.ZERO
            ));
        }

        return result;
    }
}
