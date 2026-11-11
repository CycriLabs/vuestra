package com.cycrilabs.vuestra.accounting.api.watchlist.entity;

import java.util.Set;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Ids of all groups the watched security belongs to; empty if it belongs to none.
 */
@Getter
@Setter
@NoArgsConstructor
public class UpdateWatchlistEntryGroupsDTO {
    @NotNull
    private Set<@NotNull UUID> groupIds;
}
