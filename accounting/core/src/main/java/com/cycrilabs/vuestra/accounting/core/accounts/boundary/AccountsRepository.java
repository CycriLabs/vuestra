package com.cycrilabs.vuestra.accounting.core.accounts.boundary;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CommonAbstractCriteria;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ValuationKind;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.AccountAclEntry;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account_;
import com.cycrilabs.vuestra.accounting.core.valuations.entity.Valuation;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.control.AclPredicates;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@ApplicationScoped
public class AccountsRepository {
    private final AuthenticatedUser authenticatedUser;

    @Inject
    @PersistenceUnit("accounting")
    EntityManager entityManager;

    public void persist(final Account entity) {
        entityManager.persist(entity);
    }

    /**
     * Persists the opening balance of the account as {@link ValuationKind#OPENING_ANCHOR}. It is
     * moved before the first transaction of the account when older transactions are added.
     */
    public void persistOpeningBalance(final Account entity, final BigDecimal initialBalance) {
        final BigDecimal balance = initialBalance == null ? BigDecimal.ZERO : initialBalance;
        final Valuation openingAnchor = new Valuation();
        openingAnchor.setKind(ValuationKind.OPENING_ANCHOR);
        openingAnchor.setAccount(entity);
        openingAnchor.setDate(LocalDate.now());
        openingAnchor.setAmount(balance);
        openingAnchor.setCurrency(entity.getCurrency());
        openingAnchor.setName("Opening balance");
        openingAnchor.setStatus(TransactionStatus.FINAL);
        openingAnchor.setCreator(authenticatedUser.getCreator());
        entityManager.persist(openingAnchor);
    }

    /**
     * Find the accounts the context may read.
     */
    public Stream<Account> find(final Integer top, final Integer skip,
            final AccessContext context) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Account> query = cb.createQuery(Account.class);
        final Root<Account> root = query.from(Account.class);
        query.select(root).where(accessible(cb, query, root, context, Permission.READ));
        return entityManager.createQuery(query)
                .setFirstResult(skip.intValue())
                .setMaxResults(top.intValue())
                .getResultStream();
    }

    /**
     * Count the accounts the context may read.
     */
    public Long count(final AccessContext context) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Long> query = cb.createQuery(Long.class);
        final Root<Account> root = query.from(Account.class);
        query.select(cb.count(root)).where(accessible(cb, query, root, context, Permission.READ));
        return entityManager.createQuery(query).getSingleResult();
    }

    /**
     * The IDs of the accounts the context holds at least the required permission on, to limit
     * queries on the data of accounts.
     */
    public Set<UUID> findAccessibleIds(final AccessContext context, final Permission required) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<UUID> query = cb.createQuery(UUID.class);
        final Root<Account> root = query.from(Account.class);
        query.select(root.get(Account_.id))
                .where(accessible(cb, query, root, context, required));
        return new HashSet<>(entityManager.createQuery(query).getResultList());
    }

    private static Predicate accessible(final CriteriaBuilder cb,
            final CommonAbstractCriteria query, final From<?, Account> account,
            final AccessContext context, final Permission required) {
        return AclPredicates.atLeast(cb, query, account, AccountAclEntry.class,
                AccountAclEntry.ACCOUNT, context, required);
    }

    public Account findById(final UUID id) throws DataNotFoundException {
        // use find here to directly trigger the SQL request instead of getReference() for proxy
        // in contrast to getReference(), no EntityNotFoundException is thrown if the entity is
        // not found; instead, null is returned
        final Account entity = entityManager.find(Account.class, id);
        if (entity == null) {
            final String message =
                    MessageFormat.format("No account with given ID \"{0}\" found", id);
            throw new DataNotFoundException(message);
        }
        return entity;
    }
}
