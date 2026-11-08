package com.cycrilabs.vuestra.orchestrator.web.business.query.floorplans.boundary;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.UriInfo;

import com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary.FloorPlansQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.FreeDesksQueryResource;
import com.cycrilabs.vuestra.orchestrator.web.business.command.floorplans.boundary.FloorPlanErrors;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FreeDeskDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FreeDesksRequestDTO;
import com.cycrilabs.vuestra.properties.ext.control.PropertyFilters;

@RequestScoped
public class FreeDesksQueryResourceImpl implements FreeDesksQueryResource {
    @Inject
    FloorPlansQueryService service;
    /**
     * The property filters are query parameters with variable names, so they are read here.
     */
    @Inject
    UriInfo uriInfo;

    @Override
    public List<FreeDeskDTO> read(final UUID organizationId, final LocalDate date,
            final DeskBookingSlot slot, final UUID personId, final DeskType type,
            final LocalTime startTime, final LocalTime endTime, final Integer minCapacity) {
        final FreeDesksRequestDTO request = new FreeDesksRequestDTO();
        request.setDate(date);
        request.setSlot(slot);
        request.setPersonId(personId);
        request.setType(type);
        request.setStartTime(startTime);
        request.setEndTime(endTime);
        request.setMinCapacity(minCapacity);
        request.setPropertyFilters(propertyFilters());
        return FloorPlanErrors.answer(() -> service.searchFreeDesks(organizationId, request));
    }

    private Map<String, String> propertyFilters() {
        final Map<String, String> filters = new LinkedHashMap<>();
        uriInfo.getQueryParameters().forEach((name, values) -> {
            if (name.startsWith(PropertyFilters.PREFIX) && !values.isEmpty()) {
                filters.put(name, values.get(0));
            }
        });
        return filters;
    }
}
