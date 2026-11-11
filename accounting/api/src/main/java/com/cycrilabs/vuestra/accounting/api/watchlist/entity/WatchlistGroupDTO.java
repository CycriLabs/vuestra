package com.cycrilabs.vuestra.accounting.api.watchlist.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

/**
 * Named group of the watchlist with the number of watched securities in it.
 */
@Getter
@Setter
@NoArgsConstructor
public class WatchlistGroupDTO extends BaseDTO {
    private UUID id;
    private String name;
    /**
     * Position of the group among all groups, starting at 0.
     */
    private int position;
    private long entryCount;
}
