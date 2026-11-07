package com.cycrilabs.vuestra.orchestrator.api.business.query.organizations.boundary;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.persons.api.organizations.entity.TeamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface OrganizationTeamsQueryService {
    ListDTO<TeamDTO> read(@NotNull final UUID organizationId) throws DataNotFoundException;

    TeamDTO read(@NotNull final UUID organizationId, @NotNull final UUID teamId)
            throws DataNotFoundException;
}
