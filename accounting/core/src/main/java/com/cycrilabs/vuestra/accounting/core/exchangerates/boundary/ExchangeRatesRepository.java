package com.cycrilabs.vuestra.accounting.core.exchangerates.boundary;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRatesFilterDTO;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.CurrencyConverter;
import com.cycrilabs.vuestra.accounting.core.exchangerates.entity.ExchangeRate;
import com.cycrilabs.vuestra.accounting.core.exchangerates.entity.ExchangeRate_;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.common.SortOrder;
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

    public List<ExchangeRate> findByFilter(final ExchangeRatesFilterDTO filter) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<ExchangeRate> cq = cb.createQuery(ExchangeRate.class);
        final Root<ExchangeRate> root = cq.from(ExchangeRate.class);

        cq.select(root)
                .where(createPredicates(cb, root, filter).toArray(Predicate[]::new))
                .orderBy(createOrderByClauses(cb, root, filter));

        final TypedQuery<ExchangeRate> query = entityManager.createQuery(cq);
        query.setFirstResult(filter.getSkip().intValue());
        if (filter.getTop().intValue() > 0) {
            query.setMaxResults(filter.getTop().intValue());
        }
        return query.getResultList();
    }

    public Long countByFilter(final ExchangeRatesFilterDTO filter) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        final Root<ExchangeRate> root = cq.from(ExchangeRate.class);

        cq.select(cb.count(root))
                .where(createPredicates(cb, root, filter).toArray(Predicate[]::new));

        return entityManager.createQuery(cq).getSingleResult();
    }

    /**
     * Returns the currencies of all accounts and securities.
     */
    public Set<String> findCurrenciesInUse() {
        final Set<String> currencies = new TreeSet<>();
        currencies.addAll(entityManager.createQuery(
                        "SELECT DISTINCT a.currency FROM Account a WHERE a.currency IS NOT NULL",
                        String.class)
                .getResultList());
        currencies.addAll(entityManager.createQuery(
                        "SELECT DISTINCT s.currency FROM Security s WHERE s.currency IS NOT NULL",
                        String.class)
                .getResultList());
        return currencies;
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

    private static List<Predicate> createPredicates(final CriteriaBuilder cb,
            final Root<ExchangeRate> root, final ExchangeRatesFilterDTO filter) {
        final List<Predicate> predicates = new ArrayList<>();
        if (Objects.nonNull(filter.getFromCurrency())) {
            predicates.add(cb.equal(root.get(ExchangeRate_.fromCurrency),
                    filter.getFromCurrency()));
        }
        if (Objects.nonNull(filter.getToCurrency())) {
            predicates.add(cb.equal(root.get(ExchangeRate_.toCurrency), filter.getToCurrency()));
        }
        if (Objects.nonNull(filter.getDate())) {
            predicates.add(cb.equal(root.get(ExchangeRate_.date), filter.getDate()));
        }
        if (Objects.nonNull(filter.getStartDate())) {
            predicates.add(cb.greaterThanOrEqualTo(root.get(ExchangeRate_.date),
                    filter.getStartDate()));
        }
        if (Objects.nonNull(filter.getEndDate())) {
            predicates.add(cb.lessThanOrEqualTo(root.get(ExchangeRate_.date),
                    filter.getEndDate()));
        }
        if (Objects.nonNull(filter.getSource())) {
            predicates.add(cb.equal(root.get(ExchangeRate_.source), filter.getSource()));
        }
        return predicates;
    }

    /**
     * Sorts by the requested fields, then by currency pair and date, so that pages are stable.
     * The sort fields of the API are named like the attributes of the entity.
     */
    private static List<Order> createOrderByClauses(final CriteriaBuilder cb,
            final Root<ExchangeRate> root, final ExchangeRatesFilterDTO filter) {
        final List<Order> orders = new ArrayList<>();
        if (Objects.nonNull(filter.getSort())) {
            filter.getSort().forEach(sort -> orders.add(sort.getOrder() == SortOrder.DESC
                                                        ? cb.desc(root.get(sort.getField()))
                                                        : cb.asc(root.get(sort.getField()))));
        }
        orders.add(cb.asc(root.get(ExchangeRate_.fromCurrency)));
        orders.add(cb.asc(root.get(ExchangeRate_.toCurrency)));
        orders.add(cb.asc(root.get(ExchangeRate_.date)));
        return orders;
    }
}
