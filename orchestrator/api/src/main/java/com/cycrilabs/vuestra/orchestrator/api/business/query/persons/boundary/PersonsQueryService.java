package com.cycrilabs.vuestra.orchestrator.api.business.query.persons.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.orchestrator.api.business.query.persons.entity.PersonSummaryDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonsRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Natural persons by name. Organizations have their own service; the full data of the current
 * person is part of the profile.
 */
public interface PersonsQueryService {
    PersonSummaryDTO read(final @NotNull UUID id) throws DataNotFoundException;

    /**
     * The persons matching the request, ordered by last and first name unless it sorts otherwise.
     *
     * @throws jakarta.ws.rs.BadRequestException
     *         if the request sorts by another field than {@code firstName} or {@code lastName}
     */
    ListDTO<PersonSummaryDTO> read(@Valid final PersonsRequestDTO requestParams);
}
