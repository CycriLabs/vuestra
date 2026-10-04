package com.cycrilabs.vuestra.accounting.core.exchangerates.boundary;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.core.exchangerates.control.CurrencyConverter;
import com.cycrilabs.vuestra.accounting.core.exchangerates.entity.ExchangeRate;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@ApplicationScoped
public class ExchangeRatesRepository {
    private final AuthenticatedUser authenticatedUser;

    @Inject
    @PersistenceUnit("accounting")
    EntityManager entityManager;

    public void persist(final ExchangeRate entity) {
        entity.setCreator(authenticatedUser.getCreator());
        entityManager.persist(entity);
    }

    public void remove(final ExchangeRate entity) {
        entityManager.remove(entity);
    }

    public ExchangeRate findById(final UUID id) throws DataNotFoundException {
        final ExchangeRate entity = entityManager.find(ExchangeRate.class, id);
        if (entity == null) {
            throw new DataNotFoundException(
                    MessageFormat.format("No exchange rate with given ID \"{0}\" found", id));
        }
        return entity;
    }

    public Optional<ExchangeRate> findByPairAndDate(final String fromCurrency,
            final String toCurrency, final LocalDate date) {
        return entityManager.createNamedQuery(ExchangeRate.FIND_BY_PAIR_AND_DATE,
                        ExchangeRate.class)
                .setParameter("fromCurrency", fromCurrency)
                .setParameter("toCurrency", toCurrency)
                .setParameter("date", date)
                .getResultStream()
                .findFirst();
    }

    public List<ExchangeRate> findAll() {
        return entityManager.createNamedQuery(ExchangeRate.FIND_ALL, ExchangeRate.class)
                .getResultList();
    }

    /**
     * Creates a converter with all known exchange rates.
     */
    public CurrencyConverter loadConverter() {
        return CurrencyConverter.of(findAll().stream()
                .map(rate -> new CurrencyConverter.Rate(rate.getFromCurrency(),
                        rate.getToCurrency(), rate.getDate(), rate.getRate()))
                .toList());
    }
}
