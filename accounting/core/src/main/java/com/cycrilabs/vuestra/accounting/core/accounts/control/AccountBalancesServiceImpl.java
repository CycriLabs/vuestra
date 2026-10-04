package com.cycrilabs.vuestra.accounting.core.accounts.control;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.accounts.boundary.AccountBalancesService;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.DataFilterDTO;
import com.cycrilabs.vuestra.accounting.api.shared.entity.DataPointDTO;
import com.cycrilabs.vuestra.accounting.core.accounts.boundary.AccountsRepository;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;
import com.cycrilabs.vuestra.accounting.core.balances.boundary.BalancesRepository;
import com.cycrilabs.vuestra.accounting.core.balances.control.BalanceCalculator;
import com.cycrilabs.vuestra.accounting.core.balances.entity.Balance;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class AccountBalancesServiceImpl implements AccountBalancesService {
    public static final Integer DEFAULT_DATA_POINTS = Integer.valueOf(100);

    private final AccountsRepository accountsRepository;
    private final BalancesRepository repository;

    @Override
    public ListDTO<DataPointDTO> read(final UUID accountId,
            final DataFilterDTO filterParams) throws DataNotFoundException {
        final Account account = accountsRepository.findById(accountId);
        final LocalDateTime startDate = Optional.ofNullable(filterParams.getStartDate())
                .orElse(LocalDate.now().atStartOfDay());
        final LocalDateTime endDate = Optional.ofNullable(filterParams.getEndDate())
                .orElse(LocalDate.now().atTime(LocalTime.MAX));
        final int desiredDataPoints = Optional.ofNullable(filterParams.getDesiredDataPoints())
                .orElse(DEFAULT_DATA_POINTS)
                .intValue();

        final TreeMap<LocalDate, BigDecimal> balances = new TreeMap<>();
        // the balance at the start is the one of the last day before the period
        repository.findLatestOnOrBefore(account.getId(), startDate.toLocalDate())
                .ifPresent(balance -> balances.put(balance.getDate(), balance.getBalance()));
        for (final Balance balance : repository.findByPeriod(account.getId(),
                startDate.toLocalDate(), endDate.toLocalDate())) {
            balances.put(balance.getDate(), balance.getBalance());
        }

        final List<DataPointDTO> dataPoints =
                sample(balances, startDate, endDate, desiredDataPoints);
        return new ListDTO<>(dataPoints, Long.valueOf(dataPoints.size()));
    }

    /**
     * Samples the daily balances into the desired number of equally spaced data points. Each
     * data point holds the balance at the end of the day of its timestamp.
     */
    private static List<DataPointDTO> sample(final TreeMap<LocalDate, BigDecimal> balances,
            final LocalDateTime startDate, final LocalDateTime endDate,
            final int desiredDataPoints) {
        final Duration slotDuration =
                Duration.between(startDate, endDate).dividedBy(desiredDataPoints);
        final List<DataPointDTO> dataPoints = new ArrayList<>();
        for (int i = 0; i < desiredDataPoints; i++) {
            final LocalDateTime slotStart = startDate.plus(slotDuration.multipliedBy(i));
            final DataPointDTO dataPoint = new DataPointDTO();
            dataPoint.setDate(slotStart);
            dataPoint.setValue(BalanceCalculator.balanceAt(balances, slotStart.toLocalDate()));
            dataPoints.add(dataPoint);
        }
        return dataPoints;
    }
}
