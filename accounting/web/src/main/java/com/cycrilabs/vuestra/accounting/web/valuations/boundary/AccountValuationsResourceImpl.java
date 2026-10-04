package com.cycrilabs.vuestra.accounting.web.valuations.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.valuations.boundary.ValuationsService;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.CreateValuationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.InvalidValuationException;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ReconcileAccountDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ReconciliationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.UpdateValuationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ValuationDTO;
import com.cycrilabs.vuestra.accounting.client.rest.valuations.boundary.AccountValuationsResource;
import com.cycrilabs.vuestra.accounting.client.rest.valuations.entity.ReconciliationParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class AccountValuationsResourceImpl implements AccountValuationsResource {
    private final ValuationsService controller;

    @Override
    public ValuationDTO create(final UUID accountId, final CreateValuationDTO payload) {
        try {
            return controller.create(accountId, payload);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public ListDTO<ValuationDTO> read(final UUID accountId) {
        try {
            return controller.read(accountId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public Response update(final UUID id, final UpdateValuationDTO payload) {
        try {
            controller.update(id, payload);
            return Response.noContent().build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public Response delete(final UUID id) {
        try {
            controller.delete(id);
            return Response.noContent().build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final InvalidValuationException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public ReconciliationDTO previewReconciliation(final UUID accountId,
            final ReconciliationParamDTO params) {
        final ReconcileAccountDTO payload = new ReconcileAccountDTO();
        payload.setDate(params.getDate());
        payload.setBalance(params.getBalance());
        try {
            return controller.previewReconciliation(accountId, payload);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public ReconciliationDTO reconcile(final UUID accountId, final ReconcileAccountDTO payload) {
        try {
            return controller.reconcile(accountId, payload);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }
}
