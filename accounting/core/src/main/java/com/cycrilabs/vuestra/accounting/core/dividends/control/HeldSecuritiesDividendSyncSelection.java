package com.cycrilabs.vuestra.accounting.core.dividends.control;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.core.investments.boundary.InvestmentsRepository;

/**
 * Synchronizes the dividends of the securities held today in any investment account.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class HeldSecuritiesDividendSyncSelection implements DividendSyncSelection {
    private final InvestmentsRepository repository;

    @Override
    public Set<UUID> securityIds() {
        return new HashSet<>(repository.findHeldSecurityIds(LocalDate.now()));
    }
}
