package com.cycrilabs.vuestra.accounting.web.accounts.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.accounts.boundary.AccountsService;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountDTO;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.CreateAccountDTO;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.InvalidAccountException;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.UpdateAccountDTO;
import com.cycrilabs.vuestra.accounting.client.rest.accounts.boundary.AccountsResource;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class AccountsResourceImpl implements AccountsResource {
    /**
     * The standalone resources know nothing about the user's person and organizations, so they
     * only see accounts visible to all authenticated users; the platform uses the orchestrator.
     */
    private static final AccessContext ACCESS_CONTEXT = AccessContext.of(null, List.of());
    private final AccountsService controller;

    @Override
    public AccountDTO create(final CreateAccountDTO payload) {
        try {
            return controller.create(payload);
        } catch (final InvalidAccountException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public ListDTO<AccountDTO> read(final ListRequestParamDTO listRequestParam) {
        return controller.read(ListRequestParamMapper.toPageRequest(listRequestParam),
                ACCESS_CONTEXT);
    }

    @Override
    public AccountDTO read(final UUID id) {
        try {
            return controller.read(id, ACCESS_CONTEXT);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public Response update(final UUID id, final UpdateAccountDTO payload) {
        try {
            controller.update(id, payload);
            return Response.noContent().build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final InvalidAccountException e) {
            throw new BadRequestException(e.getMessage());
        }
    }
}
