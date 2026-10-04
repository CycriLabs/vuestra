package com.cycrilabs.vuestra.orchestrator.web.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.RulesQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.RulesQueryResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class RulesQueryResourceImpl implements RulesQueryResource {
    private final RulesQueryService service;

    @Override
    public ListDTO<RuleDTO> read() {
        return service.read();
    }

    @Override
    public RuleDTO read(final UUID id) {
        try {
            return service.read(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }
}
