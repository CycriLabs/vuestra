package com.cycrilabs.vuestra.accounting.core.watchlist.control;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.core.investments.control.SecurityPriceSyncSelection;
import com.cycrilabs.vuestra.accounting.core.watchlist.boundary.WatchlistRepository;

/**
 * Synchronizes the prices of the watched securities.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class WatchlistPriceSyncSelection implements SecurityPriceSyncSelection {
    private final WatchlistRepository repository;

    @Override
    public Set<UUID> securityIds() {
        return repository.findAll()
                .stream()
                .map(entry -> entry.getSecurity().getId())
                .collect(Collectors.toSet());
    }
}
