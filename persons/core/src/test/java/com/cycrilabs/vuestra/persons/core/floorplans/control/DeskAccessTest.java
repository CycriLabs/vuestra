package com.cycrilabs.vuestra.persons.core.floorplans.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class DeskAccessTest {
    private static final UUID SALES = UUID.randomUUID();
    private static final UUID DEV = UUID.randomUUID();

    @Test
    void openPlansAndDesksAreBookableForEveryone() {
        assertThat(DeskAccess.mayBook(Set.of(), List.of(), List.of())).isTrue();
    }

    @Test
    void restrictedPlansNeedOneOfTheirTeams() {
        assertThat(DeskAccess.mayBook(Set.of(DEV), List.of(SALES, DEV), List.of())).isTrue();
        assertThat(DeskAccess.mayBook(Set.of(DEV), List.of(SALES), List.of())).isFalse();
        assertThat(DeskAccess.mayBook(Set.of(), List.of(SALES), List.of())).isFalse();
    }

    @Test
    void restrictedDesksNeedOneOfTheirTeamsAsWell() {
        assertThat(DeskAccess.mayBook(Set.of(DEV), List.of(), List.of(DEV))).isTrue();
        assertThat(DeskAccess.mayBook(Set.of(SALES), List.of(), List.of(DEV))).isFalse();
        assertThat(DeskAccess.mayBook(Set.of(SALES), List.of(SALES), List.of(DEV))).isFalse();
        assertThat(DeskAccess.mayBook(Set.of(SALES, DEV), List.of(SALES), List.of(DEV)))
                .isTrue();
    }

    @Test
    void hiddenPlansAreOnlyShownToTheirTeams() {
        assertThat(DeskAccess.maySee(Set.of(), List.of(SALES), false)).isTrue();
        assertThat(DeskAccess.maySee(Set.of(), List.of(SALES), true)).isFalse();
        assertThat(DeskAccess.maySee(Set.of(SALES), List.of(SALES), true)).isTrue();
        // a hidden plan without teams is open to everyone
        assertThat(DeskAccess.maySee(Set.of(), List.of(), true)).isTrue();
    }
}
