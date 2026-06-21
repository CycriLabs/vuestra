package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.institutions.boundary.InstitutionsService;
import com.cycrilabs.vuestra.accounting.api.institutions.entity.InstitutionDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.InstitutionsQueryService;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class InstitutionsQueryServiceImpl implements InstitutionsQueryService {
    private final InstitutionsService service;

    @Override
    public ListDTO<InstitutionDTO> read(final PageRequestDTO listRequestParam) {
        return service.read(listRequestParam);
    }

    @Override
    public InstitutionDTO read(final UUID id) throws DataNotFoundException {
        return service.read(id);
    }
}
