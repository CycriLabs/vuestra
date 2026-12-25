package com.cycrilabs.vuestra.accounting.core.watchlist.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

class WatchlistPricePolicyTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 10, 21);

    @Test
    void aPriceOfTheLastAllowedDayIsNotStale() {
        assertThat(WatchlistPricePolicy.isStale(TODAY.minusDays(5), TODAY, 5)).isFalse();
        assertThat(WatchlistPricePolicy.isStale(TODAY, TODAY, 0)).isFalse();
    }

    @Test
    void aPriceOlderThanTheAllowedDaysIsStale() {
        assertThat(WatchlistPricePolicy.isStale(TODAY.minusDays(6), TODAY, 5)).isTrue();
        assertThat(WatchlistPricePolicy.isStale(TODAY.minusDays(1), TODAY, 0)).isTrue();
    }

    @Test
    void theLastSuccessfulRunWinsOverTheSuccessesOfTheSecurities() {
        final Instant lastSuccessfulSyncAt = WatchlistPricePolicy.lastSuccessfulSyncAt(
                Instant.parse("2026-10-17T05:00:00Z"),
                List.of(Instant.parse("2026-10-20T05:00:00Z")));

        assertThat(lastSuccessfulSyncAt).isEqualTo(Instant.parse("2026-10-17T05:00:00Z"));
    }

    @Test
    void withoutASuccessfulRunTheLatestSuccessOfASecurityIsUsed() {
        final Instant lastSuccessfulSyncAt = WatchlistPricePolicy.lastSuccessfulSyncAt(null,
                Arrays.asList(Instant.parse("2026-10-16T05:00:00Z"), null,
                        Instant.parse("2026-10-17T05:00:00Z")));

        assertThat(lastSuccessfulSyncAt).isEqualTo(Instant.parse("2026-10-17T05:00:00Z"));
    }

    @Test
    void withoutAnySuccessTheLastSuccessfulSyncIsUnknown() {
        assertThat(WatchlistPricePolicy.lastSuccessfulSyncAt(null,
                Arrays.asList(null, null))).isNull();
        assertThat(WatchlistPricePolicy.lastSuccessfulSyncAt(null, List.of())).isNull();
    }
}
