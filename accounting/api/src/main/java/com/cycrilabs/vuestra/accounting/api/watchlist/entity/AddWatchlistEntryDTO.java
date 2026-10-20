package com.cycrilabs.vuestra.accounting.api.watchlist.entity;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AddWatchlistEntryDTO {
    @NotNull
    private UUID securityId;
}
