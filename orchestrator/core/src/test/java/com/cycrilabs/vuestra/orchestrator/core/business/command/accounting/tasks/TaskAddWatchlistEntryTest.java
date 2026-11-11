package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import jakarta.ws.rs.NotFoundException;

import org.cibseven.bpm.engine.delegate.DelegateExecution;
import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.investments.boundary.SecuritiesService;
import com.cycrilabs.vuestra.accounting.api.watchlist.boundary.WatchlistGroupsService;
import com.cycrilabs.vuestra.accounting.api.watchlist.boundary.WatchlistService;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.AddWatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistEntryDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.control.GeneralVariableAccessor;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

class TaskAddWatchlistEntryTest {
    @Test
    void executingTaskReportsAGroupDeletedSinceValidationAsNotFound() {
        final UUID deletedGroup = UUID.randomUUID();
        final WatchlistService watchlist = watchlistAdding(payload -> {
            throw new DataNotFoundException(
                    "No watchlist group with given ID \"" + deletedGroup + "\" found");
        });
        final FakeAccessor accessor = new FakeAccessor(payloadWithGroup(deletedGroup));

        assertThatThrownBy(() -> executeAddTask(watchlist, accessor))
                .isInstanceOf(NotFoundException.class)
                .isNotInstanceOf(ProcessValidationError.class)
                .hasMessageContaining(deletedGroup.toString());
        assertThat(accessor.processResult).isNull();
    }

    @Test
    void executingTaskStoresTheAddedEntryAsProcessResult() throws Exception {
        final WatchlistEntryDTO added = new WatchlistEntryDTO();
        final FakeAccessor accessor = new FakeAccessor(payloadWithGroup(UUID.randomUUID()));

        executeAddTask(watchlistAdding(payload -> added), accessor);

        assertThat(accessor.processResult).isSameAs(added);
    }

    private static void executeAddTask(final WatchlistService watchlist,
            final GeneralVariableAccessor accessor) throws Exception {
        final TaskAddWatchlistEntry task = new TaskAddWatchlistEntry(watchlist,
                unused(SecuritiesService.class), unused(WatchlistGroupsService.class)) {
            {
                generalVariableAccessor = accessor;
            }
        };
        task.execute();
    }

    private static AddWatchlistEntryDTO payloadWithGroup(final UUID groupId) {
        final AddWatchlistEntryDTO payload = new AddWatchlistEntryDTO();
        payload.setSecurityId(UUID.randomUUID());
        payload.setGroupIds(Set.of(groupId));
        return payload;
    }

    private static WatchlistService watchlistAdding(final AddBehaviour add) {
        return (WatchlistService) Proxy.newProxyInstance(WatchlistService.class.getClassLoader(),
                new Class<?>[] { WatchlistService.class }, (proxy, method, args) -> {
                    if (method.getName().equals("add")) {
                        return add.add((AddWatchlistEntryDTO) args[0]);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
    }

    private static <T> T unused(final Class<T> type) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] { type },
                (proxy, method, args) -> {
                    throw new UnsupportedOperationException(method.getName());
                }));
    }

    @FunctionalInterface
    private interface AddBehaviour {
        WatchlistEntryDTO add(AddWatchlistEntryDTO payload) throws DataNotFoundException;
    }

    private static final class FakeAccessor extends GeneralVariableAccessor {
        private final AddWatchlistEntryDTO payload;
        private Object processResult;

        FakeAccessor(final AddWatchlistEntryDTO payload) {
            super(null, executionWithoutVariables());
            this.payload = payload;
        }

        @Override
        public boolean isValidateOnly() {
            return false;
        }

        @Override
        public <T> T getPayload(final Class<T> type) {
            return type.cast(payload);
        }

        @Override
        public void setProcessResult(final Object result) {
            processResult = result;
        }

        private static DelegateExecution executionWithoutVariables() {
            return (DelegateExecution) Proxy.newProxyInstance(
                    DelegateExecution.class.getClassLoader(),
                    new Class<?>[] { DelegateExecution.class }, (proxy, method, args) -> {
                        if (method.getName().equals("getVariables")) {
                            return Map.of();
                        }
                        throw new UnsupportedOperationException(method.getName());
                    });
        }
    }
}
