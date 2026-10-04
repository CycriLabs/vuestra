package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.rules.boundary.RulesService;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.RulesQueryService;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class RulesQueryServiceImpl implements RulesQueryService {
    private final RulesService service;

    @Override
    public ListDTO<RuleDTO> read() {
        return service.read();
    }

    @Override
    public RuleDTO read(final UUID id) throws DataNotFoundException {
        return service.read(id);
    }
}
