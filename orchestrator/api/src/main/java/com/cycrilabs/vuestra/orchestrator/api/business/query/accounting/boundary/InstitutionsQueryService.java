package com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;

import com.cycrilabs.vuestra.accounting.api.institutions.entity.InstitutionDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface InstitutionsQueryService {
    ListDTO<InstitutionDTO> read(@Valid final PageRequestDTO listRequestParam);

    InstitutionDTO read(final UUID id) throws DataNotFoundException;
}
