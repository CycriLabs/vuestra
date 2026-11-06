package com.cycrilabs.vuestra.persons.core.floorplans.control;

import static com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot.AFTERNOON;
import static com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot.FULL_DAY;
import static com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot.MORNING;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.SlotCapacityDTO;

class DeskBookingCapacityTest {
    @Test
    void capacityIsAShareOfTheActiveDesksRoundedDown() {
        assertThat(DeskBookingCapacity.capacity(20, 50)).isEqualTo(10);
        assertThat(DeskBookingCapacity.capacity(9, 50)).isEqualTo(4);
        assertThat(DeskBookingCapacity.capacity(20, 100)).isEqualTo(20);
    }

    @Test
    void capacityIsAtLeastOneDesk() {
        assertThat(DeskBookingCapacity.capacity(3, 10)).isEqualTo(1);
        assertThat(DeskBookingCapacity.capacity(0, 50)).isZero();
    }

    @Test
    void fullDayBookingsTakeBothHalves() {
        final Map<DeskBookingSlot, Long> bookings = Map.of(FULL_DAY, 2L, MORNING, 1L);

        assertThat(DeskBookingCapacity.perSlot(4, bookings)).containsExactly(
                new SlotCapacityDTO(FULL_DAY, 4, 3, 1),
                new SlotCapacityDTO(MORNING, 4, 3, 1),
                new SlotCapacityDTO(AFTERNOON, 4, 2, 2));
    }

    @Test
    void fullDayNeedsRoomInBothHalves() {
        final Map<DeskBookingSlot, Long> bookings = Map.of(MORNING, 2L);

        assertThat(DeskBookingCapacity.hasRoom(AFTERNOON, 2, bookings)).isTrue();
        assertThat(DeskBookingCapacity.hasRoom(MORNING, 2, bookings)).isFalse();
        assertThat(DeskBookingCapacity.hasRoom(FULL_DAY, 2, bookings)).isFalse();
    }

    @Test
    void freeDesksAreNeverNegative() {
        // bookings made before the cap was lowered stay valid
        assertThat(DeskBookingCapacity.perSlot(1, Map.of(MORNING, 3L)))
                .contains(new SlotCapacityDTO(MORNING, 1, 3, 0));
    }
}
