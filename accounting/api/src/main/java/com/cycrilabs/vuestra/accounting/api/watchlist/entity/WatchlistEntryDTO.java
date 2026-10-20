package com.cycrilabs.vuestra.accounting.api.watchlist.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityDTO;
import com.cycrilabs.vuestra.service.api.common.BaseDTO;

/**
 * Security on the watchlist; {@code createdAt} is the time the security was added.
 */
@Getter
@Setter
@NoArgsConstructor
public class WatchlistEntryDTO extends BaseDTO {
    private UUID id;
    private UUID securityId;
    private SecurityDTO security;
    private LocalDateTime createdAt;
}
