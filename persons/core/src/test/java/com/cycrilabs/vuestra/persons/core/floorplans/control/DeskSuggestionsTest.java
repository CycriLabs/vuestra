package com.cycrilabs.vuestra.persons.core.floorplans.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.BookingPersonDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskSuggestionDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FreeDeskDTO;
import com.cycrilabs.vuestra.persons.core.floorplans.control.DeskSuggestions.Position;
import com.cycrilabs.vuestra.persons.core.floorplans.control.DeskSuggestions.Seat;

class DeskSuggestionsTest {
    private static final UUID PLAN = UUID.randomUUID();
    private static final UUID OTHER_PLAN = UUID.randomUUID();
    private static final BookingPersonDTO ANNA = new BookingPersonDTO(UUID.randomUUID(), "Anna",
            "Schmidt");
    private static final BookingPersonDTO BEN = new BookingPersonDTO(UUID.randomUUID(), "Ben",
            "Meyer");

    private static FreeDeskDTO free(final UUID floorPlanId, final String floorId,
            final String markerId) {
        return new FreeDeskDTO(floorPlanId, "HQ", null, floorId, null, UUID.randomUUID(),
                markerId, markerId.toUpperCase(), DeskType.DESK, null, null, Map.of());
    }

    @Test
    void ordersFreeDesksByTheDistanceToTheNearestColleague() {
        final Map<UUID, Map<String, Position>> positions = Map.of(PLAN, Map.of(
                "a1", new Position(0, 0),
                "a2", new Position(100, 0),
                "a3", new Position(400, 0),
                "anna", new Position(90, 0),
                "ben", new Position(410, 0)));

        final List<DeskSuggestionDTO> suggestions = DeskSuggestions.nearest(
                List.of(free(PLAN, "f1", "a1"), free(PLAN, "f1", "a2"), free(PLAN, "f1", "a3")),
                List.of(new Seat(PLAN, "f1", "anna", "A-9", ANNA),
                        new Seat(PLAN, "f1", "ben", "B-9", BEN)),
                positions, 5);

        assertThat(suggestions)
                .extracting(suggestion -> suggestion.desk().markerId(),
                        DeskSuggestionDTO::colleague, DeskSuggestionDTO::distance)
                .containsExactly(tuple("a2", ANNA, 10.0), tuple("a3", BEN, 10.0),
                        tuple("a1", ANNA, 90.0));
    }

    @Test
    void onlySuggestsDesksOnTheFloorOfAColleague() {
        final Map<UUID, Map<String, Position>> positions = Map.of(
                PLAN, Map.of("a1", new Position(0, 0), "b1", new Position(0, 0),
                        "anna", new Position(5, 0)),
                OTHER_PLAN, Map.of("c1", new Position(0, 0)));

        final List<DeskSuggestionDTO> suggestions = DeskSuggestions.nearest(
                List.of(free(PLAN, "f2", "b1"), free(OTHER_PLAN, "f1", "c1"),
                        free(PLAN, "f1", "a1")),
                List.of(new Seat(PLAN, "f1", "anna", "A-9", ANNA)), positions, 5);

        assertThat(suggestions).extracting(suggestion -> suggestion.desk().markerId())
                .containsExactly("a1");
    }

    @Test
    void skipsDesksWithoutPositionAndLimitsTheResult() {
        final Map<UUID, Map<String, Position>> positions = Map.of(PLAN, Map.of(
                "a1", new Position(1, 0), "a2", new Position(2, 0), "a3", new Position(3, 0),
                "anna", new Position(0, 0)));

        final List<DeskSuggestionDTO> suggestions = DeskSuggestions.nearest(
                List.of(free(PLAN, "f1", "a3"), free(PLAN, "f1", "x"), free(PLAN, "f1", "a2"),
                        free(PLAN, "f1", "a1")),
                List.of(new Seat(PLAN, "f1", "anna", "A-9", ANNA)), positions, 2);

        assertThat(suggestions).extracting(suggestion -> suggestion.desk().markerId())
                .containsExactly("a1", "a2");
    }
}
