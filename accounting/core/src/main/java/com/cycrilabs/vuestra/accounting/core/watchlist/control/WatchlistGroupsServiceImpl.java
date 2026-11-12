package com.cycrilabs.vuestra.accounting.core.watchlist.control;

import java.text.MessageFormat;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.watchlist.boundary.WatchlistGroupsService;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.CreateWatchlistGroupDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.DuplicateWatchlistGroupException;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.InvalidWatchlistGroupException;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.ReorderWatchlistGroupsDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistGroupDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistGroupDTO;
import com.cycrilabs.vuestra.accounting.core.watchlist.boundary.WatchlistRepository;
import com.cycrilabs.vuestra.accounting.core.watchlist.entity.WatchlistGroup;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

// the domain exceptions must not mark a surrounding transaction, e.g. of a process of the
// orchestrator, for rollback, so they reach the caller instead of a failing commit
@RequiredArgsConstructor
@Transactional(dontRollbackOn = { DuplicateWatchlistGroupException.class,
        InvalidWatchlistGroupException.class })
@RequestScoped
public class WatchlistGroupsServiceImpl implements WatchlistGroupsService {
    private final WatchlistRepository repository;
    private final WatchlistGroupMapper mapper;

    @Override
    public WatchlistGroupDTO read(final UUID groupId) throws DataNotFoundException {
        final WatchlistGroup group = find(repository.findGroups(), groupId);
        return mapper.toDTO(group, repository.countEntriesByGroup().getOrDefault(groupId, 0L));
    }

    @Override
    public WatchlistGroupDTO create(final CreateWatchlistGroupDTO payload) {
        final List<WatchlistGroup> groups = repository.findGroups();
        final String name = WatchlistGroups.normalizeName(payload.getName());
        WatchlistGroups.requireUniqueName(name, null, groups);
        final WatchlistGroup group = new WatchlistGroup();
        group.setName(name);
        group.setPosition(WatchlistGroups.nextPosition(groups));
        repository.persistGroup(group);
        return mapper.toDTO(group, 0);
    }

    @Override
    public WatchlistGroupDTO update(final UUID groupId, final UpdateWatchlistGroupDTO payload)
            throws DataNotFoundException {
        final List<WatchlistGroup> groups = repository.findGroups();
        final WatchlistGroup group = find(groups, groupId);
        final String name = WatchlistGroups.normalizeName(payload.getName());
        WatchlistGroups.requireUniqueName(name, groupId, groups);
        group.setName(name);
        return mapper.toDTO(group, repository.countEntriesByGroup().getOrDefault(groupId, 0L));
    }

    @Override
    public void delete(final UUID groupId) throws DataNotFoundException {
        final List<WatchlistGroup> groups = repository.findGroups();
        final WatchlistGroup group = find(groups, groupId);
        repository.removeGroup(group);
        WatchlistGroups.renumber(groups.stream()
                .filter(other -> other != group)
                .toList());
    }

    @Override
    public List<WatchlistGroupDTO> reorder(final ReorderWatchlistGroupsDTO payload) {
        final List<WatchlistGroup> ordered =
                WatchlistGroups.reorder(repository.findGroups(), payload.getGroupIds());
        final Map<UUID, Long> entryCounts = repository.countEntriesByGroup();
        return ordered.stream()
                .map(group -> mapper.toDTO(group, entryCounts.getOrDefault(group.getId(), 0L)))
                .toList();
    }

    private static WatchlistGroup find(final List<WatchlistGroup> groups, final UUID groupId)
            throws DataNotFoundException {
        for (final WatchlistGroup group : groups) {
            if (group.getId().equals(groupId)) {
                return group;
            }
        }
        throw new DataNotFoundException(MessageFormat.format(
                "No watchlist group with given ID \"{0}\" found", groupId));
    }
}
