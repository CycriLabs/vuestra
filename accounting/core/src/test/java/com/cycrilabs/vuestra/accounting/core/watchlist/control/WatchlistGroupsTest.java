package com.cycrilabs.vuestra.accounting.core.watchlist.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.entry;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.watchlist.entity.DuplicateWatchlistGroupException;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.InvalidWatchlistGroupException;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.accounting.core.watchlist.entity.WatchlistEntry;
import com.cycrilabs.vuestra.accounting.core.watchlist.entity.WatchlistGroup;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

class WatchlistGroupsTest {
    @Test
    void trimsTheName() {
        assertThat(WatchlistGroups.normalizeName("  Dividend stocks \t")).isEqualTo(
                "Dividend stocks");
    }

    @Test
    void rejectsANameAnotherGroupHasRegardlessOfCase() {
        final List<WatchlistGroup> groups = List.of(group("Dividend stocks", 0));

        assertThatThrownBy(() -> WatchlistGroups.requireUniqueName("dividend STOCKS", null, groups))
                .isInstanceOf(DuplicateWatchlistGroupException.class)
                .hasMessageContaining("dividend STOCKS");
    }

    @Test
    void acceptsANewName() {
        final List<WatchlistGroup> groups = List.of(group("Dividend stocks", 0));

        assertThatCode(() -> WatchlistGroups.requireUniqueName("Growth", null, groups))
                .doesNotThrowAnyException();
    }

    @Test
    void acceptsTheOwnNameOfARenamedGroupInAnotherCase() {
        final WatchlistGroup group = group("Dividend stocks", 0);

        assertThatCode(() -> WatchlistGroups.requireUniqueName("dividend stocks", group.getId(),
                List.of(group, group("Growth", 1))))
                .doesNotThrowAnyException();
    }

    @Test
    void rejectsTheNameOfAnotherGroupForARenamedGroup() {
        final WatchlistGroup group = group("Dividend stocks", 0);

        assertThatThrownBy(() -> WatchlistGroups.requireUniqueName("growth", group.getId(),
                List.of(group, group("Growth", 1))))
                .isInstanceOf(DuplicateWatchlistGroupException.class);
    }

    @Test
    void appendsNewGroupsAfterTheLastPosition() {
        assertThat(WatchlistGroups.nextPosition(List.of())).isZero();
        assertThat(WatchlistGroups.nextPosition(List.of(group("A", 0), group("B", 4))))
                .isEqualTo(5);
    }

    @Test
    void renumbersTheGroupsByTheirOrder() {
        final List<WatchlistGroup> groups = List.of(group("A", 2), group("B", 5));

        WatchlistGroups.renumber(groups);

        assertThat(groups).extracting(WatchlistGroup::getPosition).containsExactly(0, 1);
    }

    @Test
    void ordersTheGroupsAsTheIds() {
        final WatchlistGroup a = group("A", 0);
        final WatchlistGroup b = group("B", 1);
        final WatchlistGroup c = group("C", 2);

        final List<WatchlistGroup> ordered = WatchlistGroups.reorder(new ArrayList<>(
                List.of(a, b, c)), List.of(c.getId(), a.getId(), b.getId()));

        assertThat(ordered).containsExactly(c, a, b);
        assertThat(c.getPosition()).isZero();
        assertThat(a.getPosition()).isEqualTo(1);
        assertThat(b.getPosition()).isEqualTo(2);
    }

    @Test
    void rejectsAnOrderWithoutAllGroups() {
        final WatchlistGroup a = group("A", 0);
        final WatchlistGroup b = group("B", 1);

        assertThatThrownBy(() -> WatchlistGroups.reorder(List.of(a, b), List.of(a.getId())))
                .isInstanceOf(InvalidWatchlistGroupException.class);
    }

    @Test
    void rejectsAnOrderWithAnUnknownGroup() {
        final WatchlistGroup a = group("A", 0);

        assertThatThrownBy(() -> WatchlistGroups.reorder(List.of(a),
                List.of(a.getId(), UUID.randomUUID())))
                .isInstanceOf(InvalidWatchlistGroupException.class);
    }

    @Test
    void rejectsAnOrderWithADuplicateGroup() {
        final WatchlistGroup a = group("A", 0);
        final WatchlistGroup b = group("B", 1);

        assertThatThrownBy(() -> WatchlistGroups.reorder(List.of(a, b),
                List.of(a.getId(), a.getId(), b.getId())))
                .isInstanceOf(InvalidWatchlistGroupException.class);
        assertThat(a.getPosition()).isZero();
        assertThat(b.getPosition()).isEqualTo(1);
    }

    @Test
    void resolvesTheGroupsOfTheIds() throws DataNotFoundException {
        final WatchlistGroup a = group("A", 0);
        final WatchlistGroup b = group("B", 1);

        assertThat(WatchlistGroups.resolve(List.of(a, b), Set.of(b.getId()))).containsExactly(b);
        assertThat(WatchlistGroups.resolve(List.of(a, b), Set.of())).isEmpty();
    }

    @Test
    void rejectsAnUnknownGroupId() {
        final WatchlistGroup a = group("A", 0);
        final UUID unknown = UUID.randomUUID();

        assertThatThrownBy(() -> WatchlistGroups.resolve(List.of(a), Set.of(a.getId(), unknown)))
                .isInstanceOf(DataNotFoundException.class)
                .hasMessageContaining(unknown.toString());
    }

    @Test
    void countsTheEntriesPerGroup() {
        final WatchlistGroup a = group("A", 0);
        final WatchlistGroup b = group("B", 1);
        final WatchlistGroup empty = group("C", 2);

        assertThat(WatchlistGroups.countEntries(List.of(watched(a, b), watched(a), watched())))
                .containsOnly(entry(a.getId(), 2L), entry(b.getId(), 1L))
                .doesNotContainKey(empty.getId());
    }

    private static WatchlistEntry watched(final WatchlistGroup... groups) {
        final WatchlistEntry entry = new WatchlistEntry();
        entry.setSecurity(new Security());
        entry.setGroups(Set.of(groups));
        return entry;
    }

    private static WatchlistGroup group(final String name, final int position) {
        final WatchlistGroup group = new WatchlistGroup();
        group.setId(UUID.randomUUID());
        group.setName(name);
        group.setPosition(position);
        return group;
    }
}
