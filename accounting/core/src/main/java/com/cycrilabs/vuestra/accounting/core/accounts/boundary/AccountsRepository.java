package com.cycrilabs.vuestra.accounting.core.accounts.boundary;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.UUID;
import java.util.stream.Stream;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ValuationKind;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.AccountBalanceEntry;
import com.cycrilabs.vuestra.accounting.core.valuations.entity.Valuation;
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

    public void persistInitialBalance(final Account entity, final BigDecimal initialBalance) {
        final BigDecimal balance = initialBalance == null ? BigDecimal.ZERO : initialBalance;
        final AccountBalanceEntry balanceEntry = new AccountBalanceEntry();
        balanceEntry.setAccount(entity);
        balanceEntry.setBalance(balance);
        balanceEntry.setChange(balance);
        balanceEntry.setCreator(authenticatedUser.getCreator());
        entityManager.persist(balanceEntry);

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

    public Stream<Account> findAll(final Integer top, final Integer skip) {
        return entityManager.createNamedQuery(Account.FIND_ALL, Account.class)
                .setFirstResult(skip.intValue())
                .setMaxResults(top.intValue())
                .getResultStream();
    }

    public Long count() {
        return entityManager.createNamedQuery(Account.COUNT_ALL, Long.class)
                .getSingleResult();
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
