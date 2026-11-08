package com.cycrilabs.vuestra.orchestrator.core.business.query.floorplans.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.BookingPersonDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.OccupancyDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.OccupancyDayDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.PresenceReportDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.PresenceReportEntryDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.PresenceReportPersonDTO;

class DeskAnalyticsCsvTest {
    private static final LocalDate MONDAY = LocalDate.of(2026, 11, 2);
    private static final UUID HQ = UUID.randomUUID();

    @Test
    void writesTheOccupancyPerDayAndFloorPlan() {
        final String csv = DeskAnalyticsCsv.occupancy(new OccupancyDTO(MONDAY, MONDAY, 0, 0,
                List.of(new OccupancyDayDTO(MONDAY, HQ, "HQ, 2nd floor", 3, 8),
                        new OccupancyDayDTO(MONDAY.plusDays(5), HQ, "HQ, 2nd floor", 0, 0)),
                List.of()));

        assertThat(csv).startsWith(DeskBookingsCsv.BOM);
        assertThat(csv.substring(1).split("\r\n")).containsExactly(
                "Date,Floor plan,Booked slots,Bookable slots,Occupancy %",
                "2026-11-02,\"HQ, 2nd floor\",3,8,37.5",
                "2026-11-07,\"HQ, 2nd floor\",0,0,");
    }

    @Test
    void writesOneRowPerPersonAndOneColumnPerDay() {
        final String csv = DeskAnalyticsCsv.presenceReport(new PresenceReportDTO(MONDAY,
                MONDAY.plusDays(2), List.of(new PresenceReportPersonDTO(
                        new BookingPersonDTO(UUID.randomUUID(), "Anna", "Schmidt"), List.of(
                        new PresenceReportEntryDTO(MONDAY, DeskBookingSlot.FULL_DAY, null, null,
                                "HQ", "A-1"),
                        new PresenceReportEntryDTO(MONDAY.plusDays(2), DeskBookingSlot.MORNING,
                                null, null, "HQ", "A-2"),
                        new PresenceReportEntryDTO(MONDAY.plusDays(2),
                                DeskBookingSlot.AFTERNOON, null, null, "HQ", "=B-1"))))));

        assertThat(csv.substring(1).split("\r\n")).containsExactly(
                "Person,2026-11-02,2026-11-03,2026-11-04",
                "Anna Schmidt,FULL_DAY A-1,,MORNING A-2; AFTERNOON =B-1");
    }

    @Test
    void showsTheTimeRangeOfRoomBookingsInsteadOfTheSlot() {
        assertThat(DeskAnalyticsCsv.time(new PresenceReportEntryDTO(MONDAY,
                DeskBookingSlot.MORNING, LocalTime.of(9, 0), LocalTime.of(10, 30), "HQ", "R-1")))
                .isEqualTo("09:00-10:30");
        assertThat(DeskAnalyticsCsv.time(new PresenceReportEntryDTO(MONDAY,
                DeskBookingSlot.MORNING, null, null, "HQ", "A-1"))).isEqualTo("MORNING");
    }
}
