package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.watchlist.boundary.WatchlistGroupsService;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.CreateWatchlistGroupDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.ReorderWatchlistGroupsDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistGroupDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistGroupDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

class WatchlistTaskValidationsTest {
    private static final UUID DIVIDENDS = UUID.randomUUID();
    private static final UUID GROWTH = UUID.randomUUID();

    private final WatchlistGroupsService groups = new KnownGroups(Set.of(DIVIDENDS, GROWTH));

    @Test
    void acceptsExistingGroups() {
        assertThatCode(() -> WatchlistTaskValidations.requireGroups(groups,
                List.of(DIVIDENDS, GROWTH)))
                .doesNotThrowAnyException();
    }

    @Test
    void acceptsNoGroups() {
        assertThatCode(() -> WatchlistTaskValidations.requireGroups(groups, null))
                .doesNotThrowAnyException();
        assertThatCode(() -> WatchlistTaskValidations.requireGroups(groups, Set.of()))
                .doesNotThrowAnyException();
    }

    @Test
    void reportsAnUnknownGroupAsValidationError() {
        final UUID unknown = UUID.randomUUID();

        assertThatThrownBy(() -> WatchlistTaskValidations.requireGroups(groups,
                List.of(DIVIDENDS, unknown)))
                .isInstanceOf(ProcessValidationError.class)
                .hasMessageContaining(unknown.toString());
    }

    private record KnownGroups(Set<UUID> ids) implements WatchlistGroupsService {
        @Override
        public WatchlistGroupDTO read(final UUID groupId) throws DataNotFoundException {
            if (!ids.contains(groupId)) {
                throw new DataNotFoundException(
                        "No watchlist group with given ID \"" + groupId + "\" found");
            }
            final WatchlistGroupDTO group = new WatchlistGroupDTO();
            group.setId(groupId);
            return group;
        }

        @Override
        public WatchlistGroupDTO create(final CreateWatchlistGroupDTO payload) {
            throw new UnsupportedOperationException();
        }

        @Override
        public WatchlistGroupDTO update(final UUID groupId, final UpdateWatchlistGroupDTO payload) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void delete(final UUID groupId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<WatchlistGroupDTO> reorder(final ReorderWatchlistGroupsDTO payload) {
            throw new UnsupportedOperationException();
        }
    }
}
