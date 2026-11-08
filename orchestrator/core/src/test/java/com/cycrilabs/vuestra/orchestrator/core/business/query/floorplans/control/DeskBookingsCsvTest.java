package com.cycrilabs.vuestra.orchestrator.core.business.query.floorplans.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.BookingPersonDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanDTO;

class DeskBookingsCsvTest {
    private static final UUID PLAN_ID = UUID.randomUUID();

    @Test
    void writesHeaderAndRowsWithBuildingAndFloorName() {
        final FloorPlanDTO plan = new FloorPlanDTO();
        plan.setId(PLAN_ID);
        plan.setBuilding("Main");
        plan.setFloors(List.of(new FloorDTO("f1", "Ground floor")));

        final String csv = DeskBookingsCsv.write(List.of(booking("f1")), List.of(plan));

        assertThat(csv).startsWith(DeskBookingsCsv.BOM)
                .isEqualTo(DeskBookingsCsv.BOM
                        + "Date,Slot,Start,End,Floor plan,Building,Floor,Type,Desk,Title,Person,"
                        + "Created by\r\n"
                        + "2026-11-09,MORNING,,,HQ,Main,Ground floor,DESK,A-1,,Bob Builder,"
                        + "Alice Admin\r\n");
    }

    @Test
    void fallsBackToTheFloorIdWithoutFloorPlan() {
        final String csv = DeskBookingsCsv.write(List.of(booking("f9")), List.of());

        assertThat(csv)
                .endsWith("2026-11-09,MORNING,,,HQ,,f9,DESK,A-1,,Bob Builder,Alice Admin\r\n");
    }

    @Test
    void writesOnlyTheHeaderWithoutBookings() {
        assertThat(DeskBookingsCsv.write(List.of(), List.of())).isEqualTo(DeskBookingsCsv.BOM
                + "Date,Slot,Start,End,Floor plan,Building,Floor,Type,Desk,Title,Person,"
                + "Created by\r\n");
    }

    @Test
    void writesTheTimeRangeAndTitleOfRoomBookings() {
        final DeskBookingDTO booking = booking("f9");
        booking.setDeskType(DeskType.MEETING_ROOM);
        booking.setStartTime(LocalTime.of(9, 0));
        booking.setEndTime(LocalTime.of(10, 30));
        booking.setTitle("Planning");

        assertThat(DeskBookingsCsv.write(List.of(booking), List.of())).endsWith(
                "2026-11-09,MORNING,09:00,10:30,HQ,,f9,MEETING_ROOM,A-1,Planning,Bob Builder,"
                        + "Alice Admin\r\n");
    }

    @Test
    void quotesSeparatorsQuotesAndLineBreaks() {
        assertThat(DeskBookingsCsv.escape("Main, west")).isEqualTo("\"Main, west\"");
        assertThat(DeskBookingsCsv.escape("The \"big\" one")).isEqualTo("\"The \"\"big\"\" one\"");
        assertThat(DeskBookingsCsv.escape("a\nb")).isEqualTo("\"a\nb\"");
        assertThat(DeskBookingsCsv.escape("plain")).isEqualTo("plain");
    }

    @Test
    void neutralizesFormulas() {
        assertThat(DeskBookingsCsv.escape("=1+1")).isEqualTo("'=1+1");
        assertThat(DeskBookingsCsv.escape("@SUM(A1)")).isEqualTo("'@SUM(A1)");
        assertThat(DeskBookingsCsv.escape("-2,3")).isEqualTo("\"'-2,3\"");
    }

    private static DeskBookingDTO booking(final String floorId) {
        final DeskBookingDTO booking = new DeskBookingDTO();
        booking.setFloorPlanId(PLAN_ID);
        booking.setFloorPlanName("HQ");
        booking.setFloorId(floorId);
        booking.setDeskNumber("A-1");
        booking.setDate(LocalDate.of(2026, 11, 9));
        booking.setSlot(DeskBookingSlot.MORNING);
        booking.setPerson(new BookingPersonDTO(UUID.randomUUID(), "Bob", "Builder"));
        booking.setCreatedBy(new BookingPersonDTO(UUID.randomUUID(), "Alice", "Admin"));
        return booking;
    }
}
