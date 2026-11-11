package com.cycrilabs.vuestra.accounting.api.watchlist.entity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.SecurityFundamentalsDTO;
import com.cycrilabs.vuestra.service.api.common.BaseDTO;

/**
 * Security on the watchlist; {@code createdAt} is the time the security was added.
 */
@Getter
@Setter
@NoArgsConstructor
public class WatchlistEntryDTO extends BaseDTO {
    /**
     * Maximum length of the note of an entry.
     */
    public static final int NOTES_MAX_LENGTH = 2000;

    private UUID id;
    private UUID securityId;
    private SecurityDTO security;
    private LocalDateTime createdAt;
    /**
     * Latest known price of the security; {@code null} if no price is known.
     */
    private WatchlistPriceDTO price;
    /**
     * Latest stored key figures of the security, an object of named figures that can be extended
     * by further figures; {@code null} if none are stored.
     */
    private SecurityFundamentalsDTO keyFigures;
    /**
     * Reason the last price synchronization of the security failed; {@code null} if it succeeded
     * or was never attempted.
     */
    private String lastSyncError;
    /**
     * Ids of the groups of the entry in the order of the groups; empty if it belongs to none.
     */
    private List<UUID> groupIds;
    /**
     * Free-text note on the entry, e.g. why the security is watched; {@code null} if none.
     */
    private String notes;
    /**
     * Time the note was last changed; {@code null} if the entry has no note.
     */
    private LocalDateTime notesUpdatedAt;
}
