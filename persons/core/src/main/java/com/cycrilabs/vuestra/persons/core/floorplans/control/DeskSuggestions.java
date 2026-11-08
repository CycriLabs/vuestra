package com.cycrilabs.vuestra.persons.core.floorplans.control;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.BookingPersonDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskSuggestionDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FreeDeskDTO;

/**
 * Orders free desks by their distance to the desks of colleagues on the same floor.
 */
public final class DeskSuggestions {
    /**
     * How many desks are suggested at most.
     */
    public static final int LIMIT = 5;

    private DeskSuggestions() {
    }

    /**
     * The position of a marker in the layout.
     */
    public record Position(double x, double y) {
        double distanceTo(final Position other) {
            return Math.hypot(x - other.x, y - other.y);
        }
    }

    /**
     * The desk a colleague booked.
     */
    public record Seat(UUID floorPlanId, String floorId, String markerId, String deskNumber,
                       BookingPersonDTO colleague) {
    }

    /**
     * The free desks on a floor with a colleague's seat, each with its nearest colleague, closest
     * first and at most {@code limit}. Desks and seats without a position are skipped.
     *
     * @param positions
     *         the marker positions per floor plan
     */
    @NotNull
    public static List<DeskSuggestionDTO> nearest(@NotNull final List<FreeDeskDTO> freeDesks,
            @NotNull final List<Seat> seats,
            @NotNull final Map<UUID, Map<String, Position>> positions, final int limit) {
        final List<DeskSuggestionDTO> suggestions = new ArrayList<>();
        for (final FreeDeskDTO desk : freeDesks) {
            final Position position = positionOf(positions, desk.floorPlanId(), desk.markerId());
            if (position == null) {
                continue;
            }
            DeskSuggestionDTO best = null;
            for (final Seat seat : seats) {
                final Position seatPosition = positionOf(positions, seat.floorPlanId(),
                        seat.markerId());
                if (seatPosition == null || !seat.floorPlanId().equals(desk.floorPlanId())
                        || !Objects.equals(seat.floorId(), desk.floorId())) {
                    continue;
                }
                final double distance = position.distanceTo(seatPosition);
                if (best == null || distance < best.distance()) {
                    best = new DeskSuggestionDTO(desk, seat.colleague(), seat.deskNumber(),
                            distance);
                }
            }
            if (best != null) {
                suggestions.add(best);
            }
        }
        return suggestions.stream()
                .sorted(Comparator.comparingDouble(DeskSuggestionDTO::distance)
                        .thenComparing(suggestion -> suggestion.desk().number()))
                .limit(limit)
                .toList();
    }

    private static Position positionOf(final Map<UUID, Map<String, Position>> positions,
            final UUID floorPlanId, final String markerId) {
        final Map<String, Position> floorPlan = positions.get(floorPlanId);
        return floorPlan == null ? null : floorPlan.get(markerId);
    }
}
