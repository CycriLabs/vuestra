package com.cycrilabs.vuestra.accounting.web.rules.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.rules.boundary.RulesService;
import com.cycrilabs.vuestra.accounting.api.rules.entity.ApplyRuleDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.InvalidRuleException;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleApplicationResultDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.SaveRuleDTO;
import com.cycrilabs.vuestra.accounting.client.rest.rules.boundary.RulesResource;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class RulesResourceImpl implements RulesResource {
    /**
     * The standalone resources know nothing about the user's person and organizations, so they
     * only see accounts visible to all authenticated users; the platform uses the orchestrator.
     */
    private static final AccessContext ACCESS_CONTEXT = AccessContext.of(null, List.of());
    private final RulesService controller;

    @Override
    public RuleDTO create(final SaveRuleDTO payload) {
        try {
            return controller.create(payload);
        } catch (final InvalidRuleException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public RuleDTO update(final UUID id, final SaveRuleDTO payload) {
        try {
            return controller.update(id, payload);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final InvalidRuleException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public Response delete(final UUID id) {
        try {
            controller.delete(id);
            return Response.noContent().build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public ListDTO<RuleDTO> read() {
        return controller.read();
    }

    @Override
    public RuleDTO read(final UUID id) {
        try {
            return controller.read(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public RuleApplicationResultDTO apply(final UUID id, final ApplyRuleDTO payload) {
        try {
            return controller.apply(id, payload, ACCESS_CONTEXT);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }
}
