package com.cycrilabs.vuestra.orchestrator.api.business.query.organizations.boundary;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonStatus;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface OrganizationsQueryService {
    /**
     * Read the organizations of the current person, optionally limited to the given status.
     */
    ListDTO<OrganizationDTO> read(final PersonStatus status);

    OrganizationDTO read(@NotNull final UUID id) throws DataNotFoundException;
}
