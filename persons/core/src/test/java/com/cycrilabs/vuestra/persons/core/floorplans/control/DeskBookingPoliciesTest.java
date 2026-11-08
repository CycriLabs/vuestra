package com.cycrilabs.vuestra.persons.core.floorplans.control;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.Desk;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBookingSettings;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlan;

class DeskBookingPoliciesTest {
    private static Desk desk(final DeskType type, final boolean active) {
        final Desk desk = new Desk();
        desk.setType(type);
        desk.setActive(active);
        return desk;
    }

    private static FloorPlan floorPlan(final int capacityPercent) {
        final FloorPlan floorPlan = new FloorPlan();
        floorPlan.setCapacityPercent(capacityPercent);
        floorPlan.getDesks().add(desk(DeskType.DESK, true));
        floorPlan.getDesks().add(desk(DeskType.DESK, true));
        floorPlan.getDesks().add(desk(DeskType.DESK, true));
        floorPlan.getDesks().add(desk(DeskType.DESK, false));
        floorPlan.getDesks().add(desk(DeskType.PARKING_SPACE, true));
        floorPlan.getDesks().add(desk(DeskType.MEETING_ROOM, true));
        return floorPlan;
    }

    @Test
    void limitsUpcomingBookingsPerType() {
        final DeskBookingSettings settings = new DeskBookingSettings();
        settings.setMaxUpcomingBookings(5);
        settings.setMaxUpcomingParkingBookings(2);

        assertThat(DeskBookingPolicies.maxUpcomingBookings(settings, DeskType.DESK)).isEqualTo(5);
        assertThat(DeskBookingPolicies.maxUpcomingBookings(settings, DeskType.PARKING_SPACE))
                .isEqualTo(2);
        assertThat(DeskBookingPolicies.maxUpcomingBookings(settings, DeskType.MEETING_ROOM))
                .isZero();
    }

    @Test
    void countsTheActiveDesksOfTheType() {
        final FloorPlan floorPlan = floorPlan(100);

        assertThat(DeskBookingPolicies.activeDesks(floorPlan, DeskType.DESK)).isEqualTo(3);
        assertThat(DeskBookingPolicies.activeDesks(floorPlan, DeskType.PARKING_SPACE))
                .isEqualTo(1);
    }

    @Test
    void capsTheDesksOfTheTypeButNotMeetingRooms() {
        final FloorPlan floorPlan = floorPlan(50);

        assertThat(DeskBookingPolicies.capacity(floorPlan, DeskType.DESK)).isEqualTo(1);
        assertThat(DeskBookingPolicies.capacity(floorPlan, DeskType.PARKING_SPACE)).isEqualTo(1);
        assertThat(DeskBookingPolicies.capacity(floorPlan, DeskType.MEETING_ROOM)).isNull();
        assertThat(DeskBookingPolicies.capacity(floorPlan(100), DeskType.DESK)).isNull();
    }
}
