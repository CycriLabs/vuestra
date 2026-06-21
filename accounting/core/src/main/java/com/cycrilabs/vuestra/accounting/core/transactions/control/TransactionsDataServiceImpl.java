package com.cycrilabs.vuestra.accounting.core.transactions.control;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.DataFilterDTO;
import com.cycrilabs.vuestra.accounting.api.shared.entity.DataPointDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.boundary.TransactionsDataService;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionsFilterDTO;
import com.cycrilabs.vuestra.accounting.core.accounts.boundary.AccountsRepository;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;
import com.cycrilabs.vuestra.accounting.core.transactions.boundary.TransactionsRepository;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class TransactionsDataServiceImpl implements TransactionsDataService {
    public static final Integer DEFAULT_DATA_POINTS = Integer.valueOf(100);

    private final AccountsRepository accountsRepository;
    private final TransactionsRepository repository;

    @Override
    public ListDTO<DataPointDTO> readData(final UUID accountId,
            final DataFilterDTO filterParams) throws DataNotFoundException {
        final Account account = accountsRepository.findById(accountId);
        final List<Transaction> transactions =
                repository.findByFilter(account.getId(), TransactionsFilterDTO.builder()
                        .startDate(filterParams.getStartDate())
                        .endDate(filterParams.getEndDate())
                        .top(null)
                        .build());
        final List<DataPointDTO> entries = processTransactions(transactions,
                Optional.ofNullable(filterParams.getStartDate())
                        .orElse(LocalDate.now().atStartOfDay()),
                Optional.ofNullable(filterParams.getEndDate())
                        .orElse(LocalDate.now().atTime(LocalTime.MAX)),
                Optional.ofNullable(filterParams.getDesiredDataPoints())
                        .orElse(DEFAULT_DATA_POINTS));
        return new ListDTO<>(entries, Long.valueOf(entries.size()));
    }

    /**
     * Processes scattered transactions into a consistent list of entries
     *
     * @param transactions List of input transactions
     * @param startDate Start date of the time range
     * @param endDate End date of the time range
     * @param desiredDataPoints Desired number of data points
     * @return List of consistent transaction entries
     */
    private List<DataPointDTO> processTransactions(
            final List<Transaction> transactions,
            final LocalDateTime startDate,
            final LocalDateTime endDate,
            final Integer desiredDataPoints
    ) {
        // Sort transactions by issue date
        final List<Transaction> sortedTransactions = transactions.stream()
                .sorted(Comparator.comparing(Transaction::getIssueDate))
                .toList();

        // Calculate time slot duration
        final Duration totalDuration = Duration.between(startDate, endDate);
        final Duration slotDuration = totalDuration.dividedBy(desiredDataPoints.longValue());

        final List<DataPointDTO> processedEntries = new ArrayList<>();
        BigDecimal runningBalance = BigDecimal.ZERO;

        // Iterate through the desired number of data points
        for (int i = 0; i < desiredDataPoints.intValue(); i++) {
            // Calculate the current slot's start and end times
            final LocalDateTime slotStart = startDate.plus(slotDuration.multipliedBy(i));
            final LocalDateTime slotEnd = (i == desiredDataPoints.intValue() - 1)
                                          ? endDate
                                          : startDate.plus(slotDuration.multipliedBy(i + 1));

            // Find transactions within this slot
            final List<Transaction> slotTransactions = sortedTransactions.stream()
                    .filter(t -> !t.getIssueDate().isBefore(slotStart) &&
                            t.getIssueDate().isBefore(slotEnd))
                    .toList();

            // Calculate total change for the slot
            final BigDecimal slotChange = slotTransactions.stream()
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // Update running balance
            runningBalance = runningBalance.add(slotChange);

            // Create entry for the slot
            final DataPointDTO entry = new DataPointDTO();
            entry.setDate(slotStart);
            entry.setValue(runningBalance);

            processedEntries.add(entry);
        }

        return processedEntries;
    }
}
