package com.cycrilabs.vuestra.accounting.core.watchlist.control;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;

import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.SecurityFundamentalsDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistPriceDTO;
import com.cycrilabs.vuestra.accounting.core.investments.entity.SecurityPrice;
import com.cycrilabs.vuestra.accounting.core.watchlist.entity.WatchlistEntry;
import com.cycrilabs.vuestra.accounting.core.watchlist.entity.WatchlistGroup;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface WatchlistEntryMapper {
    /**
     * Maps the entry with its already mapped security, price and key figures and the last error
     * of the price synchronization of its security.
     */
    @Mapping(source = "entity.id", target = "id")
    @Mapping(source = "entity.security.id", target = "securityId")
    @Mapping(source = "security", target = "security")
    @Mapping(source = "price", target = "price")
    @Mapping(source = "keyFigures", target = "keyFigures")
    @Mapping(source = "entity.security.priceSyncLastError", target = "lastSyncError")
    @Mapping(source = "entity.creator", target = "creator")
    @Mapping(source = "entity.created", target = "created")
    @Mapping(source = "entity.updated", target = "updated")
    @Mapping(source = "entity.created", target = "createdAt")
    @Mapping(source = "entity.groups", target = "groupIds", qualifiedByName = "groupIds")
    @Mapping(source = "entity.notes", target = "notes")
    @Mapping(source = "entity.notesUpdated", target = "notesUpdatedAt")
    WatchlistEntryDTO toDTO(final WatchlistEntry entity, final SecurityDTO security,
            final WatchlistPriceDTO price, final SecurityFundamentalsDTO keyFigures);

    /**
     * The ids of the groups in the order of the groups.
     */
    @Named("groupIds")
    default List<UUID> toGroupIds(final Set<WatchlistGroup> groups) {
        return groups.stream()
                .sorted(Comparator.comparingInt(WatchlistGroup::getPosition)
                        .thenComparing(WatchlistGroup::getName))
                .map(WatchlistGroup::getId)
                .toList();
    }

    /**
     * Maps the price; {@code null} if no price is known.
     */
    default WatchlistPriceDTO toPriceDTO(final SecurityPrice price, final boolean stale) {
        if (price == null) {
            return null;
        }
        final WatchlistPriceDTO dto = toPriceDTO(price);
        dto.setStale(stale);
        return dto;
    }

    @BeanMapping(ignoreUnmappedSourceProperties = { "id", "security", "creator", "created",
            "updated" })
    @Mapping(source = "price", target = "value")
    @Mapping(source = "priceTime", target = "time")
    @Mapping(target = "stale", ignore = true)
    WatchlistPriceDTO toPriceDTO(final SecurityPrice price);
}
