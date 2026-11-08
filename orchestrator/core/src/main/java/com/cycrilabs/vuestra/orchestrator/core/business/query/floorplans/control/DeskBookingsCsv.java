package com.cycrilabs.vuestra.orchestrator.core.business.query.floorplans.control;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.BookingPersonDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanDTO;

/**
 * Writes desk bookings as CSV (RFC 4180, comma separated). The text starts with a byte order
 * mark so that spreadsheet applications read it as UTF-8.
 */
public final class DeskBookingsCsv {
    static final String BOM = "﻿";
    static final List<String> HEADER = List.of("Date", "Slot", "Start", "End", "Floor plan",
            "Building", "Floor", "Type", "Desk", "Title", "Person", "Created by");
    private static final String LINE_BREAK = "\r\n";

    private DeskBookingsCsv() {
    }

    /**
     * The bookings as CSV, one row per booking in the given order.
     *
     * @param floorPlans
     *         floor plans of the bookings, for the building and the floor names
     */
    public static String write(@NotNull final Collection<DeskBookingDTO> bookings,
            @NotNull final Collection<FloorPlanDTO> floorPlans) {
        final Map<UUID, FloorPlanDTO> plans = floorPlans.stream()
                .collect(Collectors.toMap(FloorPlanDTO::getId, plan -> plan, (a, b) -> a));
        return Stream.concat(Stream.of(HEADER),
                        bookings.stream().map(booking -> row(booking, plans.get(
                                booking.getFloorPlanId()))))
                .map(DeskBookingsCsv::line)
                .collect(Collectors.joining(LINE_BREAK, BOM, LINE_BREAK));
    }

    private static List<String> row(final DeskBookingDTO booking, final FloorPlanDTO plan) {
        return List.of(
                Objects.toString(booking.getDate(), ""),
                Objects.toString(booking.getSlot(), ""),
                Objects.toString(booking.getStartTime(), ""),
                Objects.toString(booking.getEndTime(), ""),
                Objects.toString(booking.getFloorPlanName(), ""),
                plan == null ? "" : Objects.toString(plan.getBuilding(), ""),
                floorName(plan, booking.getFloorId()),
                Objects.toString(booking.getDeskType(), ""),
                Objects.toString(booking.getDeskNumber(), ""),
                Objects.toString(booking.getTitle(), ""),
                name(booking.getPerson()),
                name(booking.getCreatedBy()));
    }

    private static String floorName(final FloorPlanDTO plan, final String floorId) {
        if (plan == null || plan.getFloors() == null) {
            return Objects.toString(floorId, "");
        }
        return plan.getFloors().stream()
                .filter(floor -> floor.id().equals(floorId))
                .map(FloorDTO::name)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(Objects.toString(floorId, ""));
    }

    private static String name(final BookingPersonDTO person) {
        if (person == null) {
            return "";
        }
        return Stream.of(person.firstName(), person.lastName())
                .filter(part -> part != null && !part.isBlank())
                .collect(Collectors.joining(" "));
    }

    private static String line(final List<String> values) {
        return values.stream().map(DeskBookingsCsv::escape).collect(Collectors.joining(","));
    }

    /**
     * Quotes values with separators, quotes or line breaks; values starting with a formula
     * character get a leading apostrophe so spreadsheets do not evaluate them.
     */
    static String escape(final String value) {
        String text = value;
        if (!text.isEmpty() && "=+-@\t\r".indexOf(text.charAt(0)) >= 0) {
            text = "'" + text;
        }
        if (text.contains(",") || text.contains("\"") || text.contains("\n")
                || text.contains("\r")) {
            return '"' + text.replace("\"", "\"\"") + '"';
        }
        return text;
    }
}
