package com.cycrilabs.vuestra.accounting.core.exchangerates.control;

import java.math.BigDecimal;
import java.util.Set;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSource;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SetExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.core.exchangerates.boundary.ExchangeRatesRepository;
import com.cycrilabs.vuestra.accounting.core.exchangerates.entity.ExchangeRate;

/**
 * Database access of the synchronization; every call runs in a transaction of its own.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class ExchangeRateSyncStore {
    private final ExchangeRatesRepository repository;
    private final ExchangeRateMapper mapper;

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public Set<String> currenciesInUse() {
        return repository.findCurrenciesInUse();
    }

    /**
     * Applies a retrieved rate according to the {@link ExchangeRateSyncPolicy} in a transaction
     * of its own, so that a rate that cannot be saved does not affect the others.
     *
     * @param rate a valid rate
     */
    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public ExchangeRateSyncPolicy.Decision apply(final SetExchangeRateDTO rate) {
        final BigDecimal value = ExchangeRateSyncPolicy.normalize(rate.getRate());
        final ExchangeRate existing = repository.findByPairAndDate(rate.getFromCurrency(),
                rate.getToCurrency(), rate.getDate()).orElse(null);
        final ExchangeRate inverse = repository.findByPairAndDate(rate.getToCurrency(),
                rate.getFromCurrency(), rate.getDate()).orElse(null);
        final ExchangeRateSyncPolicy.Decision decision =
                ExchangeRateSyncPolicy.decide(existing, inverse, value);
        switch (decision) {
            case CREATE -> {
                final ExchangeRate created = mapper.fromDTO(rate);
                created.setRate(value);
                created.setSource(ExchangeRateSource.SYNCHRONIZED);
                repository.persist(created);
            }
            case UPDATE -> existing.setRate(value);
            case KEEP_MANUAL, UNCHANGED -> {
                // manually maintained rates win, unchanged rates need no update
            }
        }
        return decision;
    }
}
