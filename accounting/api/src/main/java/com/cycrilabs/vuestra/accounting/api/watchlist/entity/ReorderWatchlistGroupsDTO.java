package com.cycrilabs.vuestra.accounting.api.watchlist.entity;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Ids of all groups in their new order.
 */
@Getter
@Setter
@NoArgsConstructor
public class ReorderWatchlistGroupsDTO {
    @NotNull
    private List<@NotNull UUID> groupIds;
}
