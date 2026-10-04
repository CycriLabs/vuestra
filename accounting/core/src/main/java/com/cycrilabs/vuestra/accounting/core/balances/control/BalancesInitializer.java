package com.cycrilabs.vuestra.accounting.core.balances.control;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.control.ActivateRequestContext;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import com.cycrilabs.vuestra.accounting.core.balances.boundary.BalancesRepository;

import io.quarkus.logging.Log;
import io.quarkus.runtime.StartupEvent;

/**
 * Calculates the balances of accounts that have entries but no balances yet, e.g. after the
 * migration that introduced the balances.
 */
@ApplicationScoped
public class BalancesInitializer {
    @Inject
    BalancesRepository repository;
    @Inject
    AccountBalanceSync sync;

    @Transactional
    @ActivateRequestContext
    void onStart(@Observes final StartupEvent event) {
        final List<UUID> accountIds = repository.findAccountsWithoutBalances();
        if (!accountIds.isEmpty()) {
            Log.infof("Calculating the balances of %d accounts.",
                    Integer.valueOf(accountIds.size()));
        }
        accountIds.forEach(accountId -> sync.recalculate(accountId, null));
    }
}
