package com.cycrilabs.vuestra.accounting.core.watchlist.control;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.core.watchlist.entity.WatchlistEntry;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface WatchlistEntryMapper {
    /**
     * Maps the entry with its already mapped security.
     */
    @Mapping(source = "entity.id", target = "id")
    @Mapping(source = "entity.security.id", target = "securityId")
    @Mapping(source = "security", target = "security")
    @Mapping(source = "entity.creator", target = "creator")
    @Mapping(source = "entity.created", target = "created")
    @Mapping(source = "entity.updated", target = "updated")
    @Mapping(source = "entity.created", target = "createdAt")
    WatchlistEntryDTO toDTO(final WatchlistEntry entity, final SecurityDTO security);
}
