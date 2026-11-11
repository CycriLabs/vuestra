package com.cycrilabs.vuestra.accounting.core.watchlist.control;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.cycrilabs.vuestra.accounting.api.watchlist.entity.DuplicateWatchlistGroupException;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.InvalidWatchlistGroupException;
import com.cycrilabs.vuestra.accounting.core.watchlist.entity.WatchlistEntry;
import com.cycrilabs.vuestra.accounting.core.watchlist.entity.WatchlistGroup;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Rules for the names and the order of watchlist groups.
 */
final class WatchlistGroups {
    private WatchlistGroups() {
    }

    /**
     * The name without leading and trailing whitespace.
     */
    static String normalizeName(final String name) {
        return name.strip();
    }

    /**
     * Fails if a group other than the one with the given id has the name regardless of case.
     *
     * @param groupId
     *         id of the renamed group; {@code null} for a new group
     */
    static void requireUniqueName(final String name, final UUID groupId,
            final List<WatchlistGroup> groups) {
        final boolean taken = groups.stream()
                .filter(group -> !Objects.equals(group.getId(), groupId))
                .anyMatch(group -> group.getName().equalsIgnoreCase(name));
        if (taken) {
            throw new DuplicateWatchlistGroupException(MessageFormat.format(
                    "A watchlist group with the name \"{0}\" already exists", name));
        }
    }

    /**
     * The position after the given groups.
     */
    static int nextPosition(final List<WatchlistGroup> groups) {
        return groups.stream()
                .mapToInt(WatchlistGroup::getPosition)
                .max()
                .orElse(-1) + 1;
    }

    /**
     * Numbers the groups by their order in the list, starting at 0.
     */
    static void renumber(final List<WatchlistGroup> groups) {
        for (int i = 0; i < groups.size(); i++) {
            groups.get(i).setPosition(i);
        }
    }

    /**
     * Orders the groups as the ids and numbers them accordingly.
     *
     * @return the groups in their new order
     * @throws InvalidWatchlistGroupException
     *         if the ids contain duplicates or are not exactly the ids of the groups
     */
    static List<WatchlistGroup> reorder(final List<WatchlistGroup> groups,
            final List<UUID> groupIds) {
        final Map<UUID, WatchlistGroup> byId = groups.stream()
                .collect(Collectors.toMap(WatchlistGroup::getId, Function.identity()));
        final Set<UUID> distinctIds = new HashSet<>(groupIds);
        if (distinctIds.size() != groupIds.size() || !distinctIds.equals(byId.keySet())) {
            throw new InvalidWatchlistGroupException(
                    "The order must contain each existing watchlist group exactly once");
        }
        final List<WatchlistGroup> ordered = new ArrayList<>(groupIds.size());
        groupIds.forEach(id -> ordered.add(byId.get(id)));
        renumber(ordered);
        return ordered;
    }

    /**
     * The groups with the given ids.
     *
     * @throws DataNotFoundException
     *         if an id is not the id of one of the groups
     */
    static Set<WatchlistGroup> resolve(final List<WatchlistGroup> groups,
            final Set<UUID> groupIds) throws DataNotFoundException {
        final Map<UUID, WatchlistGroup> byId = groups.stream()
                .collect(Collectors.toMap(WatchlistGroup::getId, Function.identity()));
        final Set<WatchlistGroup> resolved = new LinkedHashSet<>();
        for (final UUID groupId : groupIds) {
            final WatchlistGroup group = byId.get(groupId);
            if (group == null) {
                throw new DataNotFoundException(MessageFormat.format(
                        "No watchlist group with given ID \"{0}\" found", groupId));
            }
            resolved.add(group);
        }
        return resolved;
    }

    /**
     * Counts the entries per group; groups without entries are left out.
     */
    static Map<UUID, Long> countEntries(final List<WatchlistEntry> entries) {
        return entries.stream()
                .flatMap(entry -> entry.getGroups().stream())
                .collect(Collectors.groupingBy(WatchlistGroup::getId, Collectors.counting()));
    }
}
