package com.cycrilabs.vuestra.accounting.core.watchlist.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.accounting.core.watchlist.entity.WatchlistEntry;

class WatchlistEntryMapperTest {
    private static final LocalDateTime ADDED = LocalDateTime.of(2026, 10, 5, 9, 30);

    private final WatchlistEntryMapper mapper = new WatchlistEntryMapperImpl();

    @Test
    void mapsTheEntryWithTheIdOfItsSecurityAndTheMappedSecurity() {
        final Security security = new Security();
        security.setId(UUID.randomUUID());
        security.setTicker("SAP");
        final WatchlistEntry entry = new WatchlistEntry();
        entry.setId(UUID.randomUUID());
        entry.setSecurity(security);
        entry.setCreator("alice");
        entry.setCreated(ADDED);
        final SecurityDTO securityDTO = new SecurityDTO();
        securityDTO.setId(security.getId());

        final WatchlistEntryDTO dto = mapper.toDTO(entry, securityDTO);

        assertThat(dto.getId()).isEqualTo(entry.getId());
        assertThat(dto.getSecurityId()).isEqualTo(security.getId());
        assertThat(dto.getSecurity()).isSameAs(securityDTO);
        assertThat(dto.getCreator()).isEqualTo("alice");
        assertThat(dto.getCreated()).isEqualTo(ADDED);
        assertThat(dto.getCreatedAt()).isEqualTo(ADDED);
    }
}
