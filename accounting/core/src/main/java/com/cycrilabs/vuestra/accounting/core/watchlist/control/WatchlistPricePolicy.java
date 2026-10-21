package com.cycrilabs.vuestra.accounting.core.watchlist.control;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collection;
import java.util.Objects;

/**
 * Freshness of the prices of the watched securities.
 */
public final class WatchlistPricePolicy {
    private WatchlistPricePolicy() {
    }

    /**
     * Whether a price of the date is older than the given number of days.
     */
    public static boolean isStale(final LocalDate date, final LocalDate today,
            final int staleAfterDays) {
        return date.isBefore(today.minusDays(staleAfterDays));
    }

    /**
     * The end of the last synchronization run that did not fail, which is only known since the
     * start of the application, or else the latest success of a watched security.
     *
     * @param runLastSuccessAt the end of the last run that did not fail in the given zone;
     *         {@code null} if there was none
     * @param securityLastSuccesses the last successful synchronizations of the watched
     *         securities; {@code null} for a security that was never synchronized
     * @return {@code null} if neither is known
     */
    public static Instant lastSuccessfulSyncAt(final LocalDateTime runLastSuccessAt,
            final ZoneId zone, final Collection<Instant> securityLastSuccesses) {
        if (runLastSuccessAt != null) {
            return runLastSuccessAt.atZone(zone).toInstant();
        }
        return securityLastSuccesses.stream()
                .filter(Objects::nonNull)
                .max(Instant::compareTo)
                .orElse(null);
    }
}
