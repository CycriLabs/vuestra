package com.cycrilabs.vuestra.accounting.api.watchlist.entity;

import java.time.Instant;
import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.ListDTO;

/**
 * Watched securities with the groups of the watchlist and the time of the last successful price
 * synchronization.
 */
@Getter
@Setter
@NoArgsConstructor
public class WatchlistDTO extends ListDTO<WatchlistEntryDTO> {
    /**
     * End of the last price synchronization run that did not fail since the start of the
     * application, or else the last time the price of a watched security was synchronized;
     * {@code null} if neither is known.
     */
    private Instant lastSuccessfulSyncAt;
    /**
     * All groups of the watchlist in their order.
     */
    private List<WatchlistGroupDTO> groups;

    public WatchlistDTO(final List<WatchlistEntryDTO> data, final Instant lastSuccessfulSyncAt,
            final List<WatchlistGroupDTO> groups) {
        super(data, Long.valueOf(data.size()));
        this.lastSuccessfulSyncAt = lastSuccessfulSyncAt;
        this.groups = groups;
    }
}
