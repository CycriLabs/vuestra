package com.cycrilabs.vuestra.accounting.core.watchlist.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.SecurityFundamentalsDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistPriceDTO;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.accounting.core.investments.entity.SecurityPrice;
import com.cycrilabs.vuestra.accounting.core.watchlist.entity.WatchlistEntry;
import com.cycrilabs.vuestra.accounting.core.watchlist.entity.WatchlistGroup;

class WatchlistEntryMapperTest {
    private static final LocalDateTime ADDED = LocalDateTime.of(2026, 10, 5, 9, 30);

    private final WatchlistEntryMapper mapper = new WatchlistEntryMapperImpl();

    @Test
    void mapsTheEntryWithTheIdOfItsSecurityAndTheMappedSecurityPriceAndKeyFigures() {
        final Security security = new Security();
        security.setId(UUID.randomUUID());
        security.setTicker("SAP");
        security.setPriceSyncLastError("yfinance returned no price");
        final WatchlistEntry entry = new WatchlistEntry();
        entry.setId(UUID.randomUUID());
        entry.setSecurity(security);
        entry.setCreator("alice");
        entry.setCreated(ADDED);
        final SecurityDTO securityDTO = new SecurityDTO();
        securityDTO.setId(security.getId());
        final WatchlistPriceDTO price = new WatchlistPriceDTO();
        final SecurityFundamentalsDTO keyFigures = new SecurityFundamentalsDTO();

        final WatchlistEntryDTO dto = mapper.toDTO(entry, securityDTO, price, keyFigures);

        assertThat(dto.getId()).isEqualTo(entry.getId());
        assertThat(dto.getSecurityId()).isEqualTo(security.getId());
        assertThat(dto.getSecurity()).isSameAs(securityDTO);
        assertThat(dto.getPrice()).isSameAs(price);
        assertThat(dto.getKeyFigures()).isSameAs(keyFigures);
        assertThat(dto.getLastSyncError()).isEqualTo("yfinance returned no price");
        assertThat(dto.getCreator()).isEqualTo("alice");
        assertThat(dto.getCreated()).isEqualTo(ADDED);
        assertThat(dto.getCreatedAt()).isEqualTo(ADDED);
    }

    @Test
    void mapsAnEntryWithoutPriceKeyFiguresAndSyncErrorToNulls() {
        final Security security = new Security();
        security.setId(UUID.randomUUID());
        final WatchlistEntry entry = new WatchlistEntry();
        entry.setSecurity(security);

        final WatchlistEntryDTO dto = mapper.toDTO(entry, new SecurityDTO(),
                mapper.toPriceDTO(null, false), null);

        assertThat(dto.getPrice()).isNull();
        assertThat(dto.getKeyFigures()).isNull();
        assertThat(dto.getLastSyncError()).isNull();
        assertThat(dto.getGroupIds()).isEmpty();
        assertThat(dto.getNotes()).isNull();
        assertThat(dto.getNotesUpdatedAt()).isNull();
    }

    @Test
    void mapsTheNoteWithTheTimeItWasLastChanged() {
        final LocalDateTime changed = LocalDateTime.of(2026, 11, 11, 9, 30);
        final Security security = new Security();
        security.setId(UUID.randomUUID());
        final WatchlistEntry entry = new WatchlistEntry();
        entry.setSecurity(security);
        entry.setNotes("Buy below 80 €");
        entry.setNotesUpdated(changed);

        final WatchlistEntryDTO dto = mapper.toDTO(entry, new SecurityDTO(), null, null);

        assertThat(dto.getNotes()).isEqualTo("Buy below 80 €");
        assertThat(dto.getNotesUpdatedAt()).isEqualTo(changed);
    }

    @Test
    void mapsTheGroupsOfTheEntryToTheirIdsInTheOrderOfTheGroups() {
        final WatchlistGroup growth = group("Growth", 1);
        final WatchlistGroup dividends = group("Dividends", 0);
        final WatchlistGroup tech = group("Tech", 2);
        final Security security = new Security();
        security.setId(UUID.randomUUID());
        final WatchlistEntry entry = new WatchlistEntry();
        entry.setSecurity(security);
        entry.setGroups(Set.of(tech, growth, dividends));

        final WatchlistEntryDTO dto = mapper.toDTO(entry, new SecurityDTO(), null, null);

        assertThat(dto.getGroupIds()).containsExactly(dividends.getId(), growth.getId(),
                tech.getId());
    }

    private static WatchlistGroup group(final String name, final int position) {
        final WatchlistGroup group = new WatchlistGroup();
        group.setId(UUID.randomUUID());
        group.setName(name);
        group.setPosition(position);
        return group;
    }

    @Test
    void mapsThePriceWithItsStaleness() {
        final Instant quotedAt = Instant.parse("2026-10-16T15:35:00Z");
        final SecurityPrice price = new SecurityPrice();
        price.setDate(LocalDate.of(2026, 10, 16));
        price.setPrice(new BigDecimal("241.35"));
        price.setCurrency("EUR");
        price.setPriceTime(quotedAt);
        price.setSource("yfinance");

        final WatchlistPriceDTO dto = mapper.toPriceDTO(price, true);

        assertThat(dto.getValue()).isEqualByComparingTo("241.35");
        assertThat(dto.getCurrency()).isEqualTo("EUR");
        assertThat(dto.getDate()).isEqualTo(LocalDate.of(2026, 10, 16));
        assertThat(dto.getTime()).isEqualTo(quotedAt);
        assertThat(dto.getSource()).isEqualTo("yfinance");
        assertThat(dto.isStale()).isTrue();
    }
}
