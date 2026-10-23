package com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Floor plans of an organization of the current person.
 */
public interface FloorPlansQueryService {
    /**
     * The floor plans without layout and desks.
     */
    ListDTO<FloorPlanDTO> read(@NotNull final UUID organizationId) throws DataNotFoundException;

    /**
     * The floor plan with layout and desks.
     */
    FloorPlanDTO read(@NotNull final UUID organizationId, @NotNull final UUID floorPlanId)
            throws DataNotFoundException;
}
