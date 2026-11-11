package com.cycrilabs.vuestra.accounting.core.watchlist.control;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistGroupDTO;
import com.cycrilabs.vuestra.accounting.core.watchlist.entity.WatchlistGroup;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface WatchlistGroupMapper {
    /**
     * Maps the group with the number of watched securities in it.
     */
    WatchlistGroupDTO toDTO(final WatchlistGroup entity, final long entryCount);
}
