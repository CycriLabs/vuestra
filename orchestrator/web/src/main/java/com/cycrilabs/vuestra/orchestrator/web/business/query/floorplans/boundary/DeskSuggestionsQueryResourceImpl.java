package com.cycrilabs.vuestra.orchestrator.web.business.query.floorplans.boundary;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary.ColleaguesQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.DeskSuggestionsQueryResource;
import com.cycrilabs.vuestra.orchestrator.web.business.command.floorplans.boundary.FloorPlanErrors;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskSuggestionDTO;

@RequiredArgsConstructor
@RequestScoped
public class DeskSuggestionsQueryResourceImpl implements DeskSuggestionsQueryResource {
    private final ColleaguesQueryService service;

    @Override
    public List<DeskSuggestionDTO> read(final UUID organizationId, final LocalDate date,
            final DeskBookingSlot slot) {
        return FloorPlanErrors.answer(() -> service.suggestDesks(organizationId, date, slot));
    }
}
