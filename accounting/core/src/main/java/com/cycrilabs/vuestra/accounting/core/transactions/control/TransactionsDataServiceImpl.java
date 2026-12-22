package com.cycrilabs.vuestra.accounting.core.transactions.control;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.TreeMap;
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
import com.cycrilabs.vuestra.accounting.core.reporting.control.ReportDates;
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
        final List<LocalDate> dates = ReportDates.sample(
                Optional.ofNullable(filterParams.getStartDate()).orElseGet(LocalDate::now),
                Optional.ofNullable(filterParams.getEndDate()).orElseGet(LocalDate::now),
                Optional.ofNullable(filterParams.getDesiredDataPoints())
                        .orElse(DEFAULT_DATA_POINTS)
                        .intValue());
        final List<DataPointDTO> entries = accumulate(transactions, dates);
        return new ListDTO<>(entries, Long.valueOf(entries.size()));
    }

    /**
     * Returns the sum of all transactions up to and including each of the ascending dates.
     */
    static List<DataPointDTO> accumulate(final List<Transaction> transactions,
            final List<LocalDate> dates) {
        final TreeMap<LocalDate, BigDecimal> changes = new TreeMap<>();
        transactions.forEach(
                transaction -> changes.merge(transaction.getDate(), transaction.getAmount(),
                        BigDecimal::add));

        final List<DataPointDTO> entries = new ArrayList<>();
        BigDecimal sum = BigDecimal.ZERO;
        for (final LocalDate date : dates) {
            while (!changes.isEmpty() && !changes.firstKey().isAfter(date)) {
                sum = sum.add(changes.pollFirstEntry().getValue());
            }
            entries.add(new DataPointDTO(date, sum));
        }
        return entries;
    }
}
