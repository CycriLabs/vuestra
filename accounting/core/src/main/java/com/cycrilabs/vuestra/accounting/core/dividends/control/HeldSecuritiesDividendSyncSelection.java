package com.cycrilabs.vuestra.accounting.core.dividends.control;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.core.accounts.boundary.AccountsRepository;
import com.cycrilabs.vuestra.accounting.core.investments.boundary.InvestmentsRepository;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;

/**
 * Synchronizes the dividends of the securities held today in any investment account.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class HeldSecuritiesDividendSyncSelection implements DividendSyncSelection {
    private final InvestmentsRepository repository;
    private final AccountsRepository accountsRepository;

    @Override
    public Set<UUID> securityIds() {
        return new HashSet<>(repository.findHeldSecurityIds(
                accountsRepository.findAccessibleIds(AccessContext.system(), Permission.READ),
                LocalDate.now()));
    }
}
