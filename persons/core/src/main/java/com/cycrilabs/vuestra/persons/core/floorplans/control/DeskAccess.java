package com.cycrilabs.vuestra.persons.core.floorplans.control;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;

/**
 * Team restrictions of floor plans and desks. A floor plan or desk without teams is open; with
 * teams, only their members may book. A desk on a restricted floor plan needs both: a team of
 * the plan and, if the desk has teams, one of those.
 */
public final class DeskAccess {
    public static final String DESK_RESTRICTED = "DESK_RESTRICTED";

    private DeskAccess() {
    }

    /**
     * Whether a person in the given teams may book the desk.
     */
    public static boolean mayBook(@NotNull final Set<UUID> personTeams,
            @NotNull final Collection<UUID> floorPlanTeams,
            @NotNull final Collection<UUID> deskTeams) {
        return isOpenTo(personTeams, floorPlanTeams) && isOpenTo(personTeams, deskTeams);
    }

    /**
     * Whether an employee, not an admin or owner, in the given teams sees the floor plan; hidden
     * plans are only shown to the members of their teams.
     */
    public static boolean maySee(@NotNull final Set<UUID> personTeams,
            @NotNull final Collection<UUID> floorPlanTeams, final boolean hiddenFromOthers) {
        return !hiddenFromOthers || isOpenTo(personTeams, floorPlanTeams);
    }

    private static boolean isOpenTo(final Set<UUID> personTeams, final Collection<UUID> teams) {
        return teams.isEmpty() || teams.stream().anyMatch(personTeams::contains);
    }
}
