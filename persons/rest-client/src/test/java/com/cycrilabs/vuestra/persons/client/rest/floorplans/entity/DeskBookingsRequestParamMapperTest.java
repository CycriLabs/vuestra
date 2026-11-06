package com.cycrilabs.vuestra.persons.client.rest.floorplans.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingStatus;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingsRequestDTO;

class DeskBookingsRequestParamMapperTest {
    @Test
    void shouldMapFilters() {
        final UUID organization = UUID.randomUUID();
        final UUID floorPlan = UUID.randomUUID();
        final UUID desk = UUID.randomUUID();
        final UUID person = UUID.randomUUID();
        final DeskBookingsRequestParamDTO params = new DeskBookingsRequestParamDTO();
        params.setFrom(LocalDate.of(2026, 1, 1));
        params.setTo(LocalDate.of(2026, 3, 31));
        params.setStatus(DeskBookingStatus.COMPLETED);
        params.setOrganizations(Set.of(organization));
        params.setFloorPlans(Set.of(floorPlan));
        params.setDesks(Set.of(desk));
        params.setPersons(Set.of(person));
        params.setSlots(Set.of(DeskBookingSlot.MORNING));
        params.setSearch("A-12");

        final DeskBookingsRequestDTO request =
                DeskBookingsRequestParamMapper.toDeskBookingsRequest(params);

        assertEquals(LocalDate.of(2026, 1, 1), request.getFrom());
        assertEquals(LocalDate.of(2026, 3, 31), request.getTo());
        assertEquals(DeskBookingStatus.COMPLETED, request.getStatus());
        assertEquals(Set.of(organization), request.getOrganizations());
        assertEquals(Set.of(floorPlan), request.getFloorPlans());
        assertEquals(Set.of(desk), request.getDesks());
        assertEquals(Set.of(person), request.getPersons());
        assertEquals(Set.of(DeskBookingSlot.MORNING), request.getSlots());
        assertEquals("A-12", request.getSearch());
    }

    @Test
    void shouldMapPaging() {
        final DeskBookingsRequestParamDTO params = new DeskBookingsRequestParamDTO();
        params.setTop(Integer.valueOf(20));
        params.setSkip(Integer.valueOf(40));

        final DeskBookingsRequestDTO request =
                DeskBookingsRequestParamMapper.toDeskBookingsRequest(params);

        assertEquals(Integer.valueOf(20), request.getTop());
        assertEquals(Integer.valueOf(40), request.getSkip());
    }

    @Test
    void shouldLeaveFiltersUnsetWhenAbsent() {
        final DeskBookingsRequestDTO request = DeskBookingsRequestParamMapper
                .toDeskBookingsRequest(new DeskBookingsRequestParamDTO());

        assertNull(request.getFrom());
        assertNull(request.getTo());
        assertNull(request.getStatus());
        assertNull(request.getOrganizations());
        assertNull(request.getFloorPlans());
        assertNull(request.getDesks());
        assertNull(request.getPersons());
        assertNull(request.getSlots());
        assertNull(request.getSearch());
        assertEquals(Integer.valueOf(100), request.getTop());
        assertEquals(Integer.valueOf(0), request.getSkip());
    }
}
