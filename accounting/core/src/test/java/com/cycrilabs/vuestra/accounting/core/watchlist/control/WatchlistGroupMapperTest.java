package com.cycrilabs.vuestra.accounting.core.watchlist.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistGroupDTO;
import com.cycrilabs.vuestra.accounting.core.watchlist.entity.WatchlistGroup;

class WatchlistGroupMapperTest {
    private final WatchlistGroupMapper mapper = new WatchlistGroupMapperImpl();

    @Test
    void mapsTheGroupWithItsEntryCount() {
        final WatchlistGroup group = new WatchlistGroup();
        group.setId(UUID.randomUUID());
        group.setName("Dividend stocks");
        group.setPosition(2);
        group.setCreator("alice");
        group.setCreated(LocalDateTime.of(2026, 11, 11, 9, 0));

        final WatchlistGroupDTO dto = mapper.toDTO(group, 3);

        assertThat(dto.getId()).isEqualTo(group.getId());
        assertThat(dto.getName()).isEqualTo("Dividend stocks");
        assertThat(dto.getPosition()).isEqualTo(2);
        assertThat(dto.getEntryCount()).isEqualTo(3);
        assertThat(dto.getCreator()).isEqualTo("alice");
        assertThat(dto.getCreated()).isEqualTo(group.getCreated());
    }
}
