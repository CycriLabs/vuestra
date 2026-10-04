package com.cycrilabs.vuestra.accounting.web.transfers.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidTransactionException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransferTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.boundary.TransfersService;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.ConfirmTransferDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.InvalidTransferException;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.LinkTransferDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.MatchTransfersDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.TransferDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.TransfersFilterDTO;
import com.cycrilabs.vuestra.accounting.client.rest.transfers.boundary.TransfersResource;
import com.cycrilabs.vuestra.accounting.client.rest.transfers.entity.TransfersFilterParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class TransfersResourceImpl implements TransfersResource {
    private final TransfersService controller;

    @Override
    public TransferDTO create(final TransferTransactionDTO payload) {
        try {
            return controller.create(payload);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final InvalidTransferException | InvalidTransactionException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public TransferDTO link(final LinkTransferDTO payload) {
        try {
            return controller.link(payload);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final InvalidTransferException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public ListDTO<TransferDTO> match(final MatchTransfersDTO payload) {
        return controller.match(payload);
    }

    @Override
    public Response confirm(final UUID id, final ConfirmTransferDTO payload) {
        try {
            controller.confirm(id, payload);
            return Response.noContent().build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final InvalidTransferException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public Response reject(final UUID id) {
        try {
            controller.reject(id);
            return Response.noContent().build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public ListDTO<TransferDTO> read(final TransfersFilterParamDTO filterParams) {
        return controller.read(
                ListRequestParamMapper.apply(TransfersFilterDTO.builder(), filterParams)
                        .status(filterParams.getStatus())
                        .build());
    }

    @Override
    public TransferDTO read(final UUID id) {
        try {
            return controller.read(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }
}
