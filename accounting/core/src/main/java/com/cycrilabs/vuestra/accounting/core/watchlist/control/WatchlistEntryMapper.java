package com.cycrilabs.vuestra.accounting.core.watchlist.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.SecurityFundamentalsDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistPriceDTO;
import com.cycrilabs.vuestra.accounting.core.investments.entity.SecurityPrice;
import com.cycrilabs.vuestra.accounting.core.watchlist.entity.WatchlistEntry;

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
    WatchlistEntryDTO toDTO(final WatchlistEntry entity, final SecurityDTO security,
            final WatchlistPriceDTO price, final SecurityFundamentalsDTO keyFigures);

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
