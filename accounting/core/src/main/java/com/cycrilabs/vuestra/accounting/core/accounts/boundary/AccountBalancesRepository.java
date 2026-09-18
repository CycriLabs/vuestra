package com.cycrilabs.vuestra.accounting.core.accounts.boundary;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.DataFilterDTO;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.AccountBalanceEntry;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.AccountBalanceEntry_;

import io.quarkus.hibernate.orm.PersistenceUnit;

@ApplicationScoped
public class AccountBalancesRepository {
    @Inject
    @PersistenceUnit("accounting")
    EntityManager entityManager;

    public List<AccountBalanceEntry> findByFilter(final Account account,
            final DataFilterDTO filterParams) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<AccountBalanceEntry> cq = cb.createQuery(AccountBalanceEntry.class);
        final Root<AccountBalanceEntry> root = cq.from(AccountBalanceEntry.class);

        final Set<Predicate> predicates = createPredicates(cb, root, filterParams, account.getId());

        cq.select(root).where(predicates.toArray(Predicate[]::new))
                .orderBy(cb.asc(root.get(AccountBalanceEntry_.CREATED)));

        final TypedQuery<AccountBalanceEntry> query = entityManager.createQuery(cq);
        return query.getResultList();
    }

    private Set<Predicate> createPredicates(final CriteriaBuilder cb,
            final Root<AccountBalanceEntry> root,
            final DataFilterDTO filterParams, final UUID accountId) {
        final Set<Predicate> predicates = new HashSet<>();
        if (Objects.nonNull(accountId)) {
            predicates.add(cb.equal(root.get(AccountBalanceEntry_.ACCOUNT_ID), accountId));
        }
        if (Objects.nonNull(filterParams.getStartDate())) {
            predicates.add(cb.greaterThanOrEqualTo(root.get(AccountBalanceEntry_.CREATED),
                    filterParams.getStartDate()));
        }
        if (Objects.nonNull(filterParams.getEndDate())) {
            predicates.add(cb.lessThan(root.get(AccountBalanceEntry_.CREATED),
                    filterParams.getEndDate()));
        }
        return predicates;
    }
}
