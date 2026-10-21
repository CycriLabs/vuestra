package com.cycrilabs.vuestra.accounting.core.watchlist.control;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

@ConfigMapping(prefix = "vuestra.accounting.watchlist")
public interface WatchlistConfig {
    /**
     * Number of days after which the latest price of a watched security is stale; the default
     * covers a weekend with a holiday next to it.
     */
    @WithDefault("5")
    int priceStaleAfterDays();
}
