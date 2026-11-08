package com.cycrilabs.vuestra.orchestrator.core.business.query.floorplans.control;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.BookingPersonDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.OccupancyDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.OccupancyDayDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.PresenceReportDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.PresenceReportEntryDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.PresenceReportPersonDTO;

/**
 * Desk booking analytics as CSV, encoded like {@link DeskBookingsCsv}.
 */
public final class DeskAnalyticsCsv {
    static final List<String> OCCUPANCY_HEADER = List.of("Date", "Floor plan", "Booked slots",
            "Bookable slots", "Occupancy %");
    private static final String LINE_BREAK = "\r\n";
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private DeskAnalyticsCsv() {
    }

    /**
     * One row per day and floor plan; the occupancy is empty on days without bookable slots.
     */
    public static String occupancy(@NotNull final OccupancyDTO occupancy) {
        return write(Stream.concat(Stream.of(OCCUPANCY_HEADER),
                occupancy.days().stream().map(DeskAnalyticsCsv::row)));
    }

    /**
     * One row per person and one column per day of the range, with the slot and desk of each
     * booking of that day.
     */
    public static String presenceReport(@NotNull final PresenceReportDTO report) {
        final List<LocalDate> dates = new ArrayList<>();
        for (LocalDate date = report.from(); !date.isAfter(report.to());
                date = date.plusDays(1)) {
            dates.add(date);
        }
        final List<String> header = new ArrayList<>();
        header.add("Person");
        dates.forEach(date -> header.add(date.toString()));
        return write(Stream.concat(Stream.of(header),
                report.persons().stream().map(person -> row(person, dates))));
    }

    private static List<String> row(final OccupancyDayDTO day) {
        return List.of(day.date().toString(), Objects.toString(day.floorPlanName(), ""),
                String.valueOf(day.bookedSlots()), String.valueOf(day.bookableSlots()),
                day.bookableSlots() == 0 ? ""
                        : BigDecimal.valueOf(day.bookedSlots()).multiply(HUNDRED)
                                .divide(BigDecimal.valueOf(day.bookableSlots()), 1,
                                        RoundingMode.HALF_UP)
                                .toPlainString());
    }

    private static List<String> row(final PresenceReportPersonDTO person,
            final List<LocalDate> dates) {
        final Map<LocalDate, String> days = person.entries().stream()
                .collect(Collectors.groupingBy(PresenceReportEntryDTO::date,
                        Collectors.mapping(entry -> time(entry) + " "
                                        + Objects.toString(entry.deskNumber(), ""),
                                Collectors.joining("; "))));
        final List<String> row = new ArrayList<>();
        row.add(name(person.person()));
        dates.forEach(date -> row.add(days.getOrDefault(date, "")));
        return row;
    }

    private static String name(final BookingPersonDTO person) {
        return Stream.of(person.firstName(), person.lastName())
                .filter(part -> part != null && !part.isBlank())
                .collect(Collectors.joining(" "));
    }

    private static String write(final Stream<List<String>> rows) {
        return rows.map(values -> values.stream().map(DeskBookingsCsv::escape)
                        .collect(Collectors.joining(",")))
                .collect(Collectors.joining(LINE_BREAK, DeskBookingsCsv.BOM, LINE_BREAK));
    }

    /**
     * The time range of a room booking, e.g. {@code 09:00-10:30}, or the slot of other bookings.
     */
    static String time(final PresenceReportEntryDTO entry) {
        return entry.startTime() == null || entry.endTime() == null
                ? Objects.toString(entry.slot(), "")
                : entry.startTime() + "-" + entry.endTime();
    }
}
