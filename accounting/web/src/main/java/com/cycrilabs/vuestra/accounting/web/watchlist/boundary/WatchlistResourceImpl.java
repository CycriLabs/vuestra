package com.cycrilabs.vuestra.accounting.web.watchlist.boundary;

import static com.cycrilabs.vuestra.jax.rs.ext.MediaType.JSON_UTF8_TYPE;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.watchlist.boundary.WatchlistGroupsService;
import com.cycrilabs.vuestra.accounting.api.watchlist.boundary.WatchlistService;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.AddWatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.CreateWatchlistGroupDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.DuplicateWatchlistGroupException;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.InvalidWatchlistGroupException;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.ReorderWatchlistGroupsDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistEntryGroupsDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistEntryNotesDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistGroupDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistGroupDTO;
import com.cycrilabs.vuestra.accounting.client.rest.watchlist.boundary.WatchlistResource;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

@RequiredArgsConstructor
@RequestScoped
public class WatchlistResourceImpl implements WatchlistResource {
    private final WatchlistService controller;
    private final WatchlistGroupsService groupsController;

    @Override
    public WatchlistDTO read() {
        return controller.read();
    }

    @Override
    public Response add(final AddWatchlistEntryDTO payload) {
        try {
            return Response.status(Response.Status.CREATED)
                    .entity(controller.add(payload))
                    .build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public Response remove(final UUID securityId) {
        try {
            controller.remove(securityId);
            return Response.noContent().build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public WatchlistEntryDTO updateEntryGroups(final UUID securityId,
            final UpdateWatchlistEntryGroupsDTO payload) {
        try {
            return controller.updateGroups(securityId, payload);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public WatchlistEntryDTO updateEntryNotes(final UUID securityId,
            final UpdateWatchlistEntryNotesDTO payload) {
        try {
            return controller.updateNotes(securityId, payload);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public Response createGroup(final CreateWatchlistGroupDTO payload) {
        try {
            return Response.status(Response.Status.CREATED)
                    .entity(groupsController.create(payload))
                    .build();
        } catch (final DuplicateWatchlistGroupException e) {
            throw conflict(e);
        }
    }

    @Override
    public WatchlistGroupDTO updateGroup(final UUID groupId,
            final UpdateWatchlistGroupDTO payload) {
        try {
            return groupsController.update(groupId, payload);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final DuplicateWatchlistGroupException e) {
            throw conflict(e);
        }
    }

    @Override
    public Response deleteGroup(final UUID groupId) {
        try {
            groupsController.delete(groupId);
            return Response.noContent().build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public List<WatchlistGroupDTO> reorderGroups(final ReorderWatchlistGroupsDTO payload) {
        try {
            return groupsController.reorder(payload);
        } catch (final InvalidWatchlistGroupException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    /**
     * jax-rs-ext has no mapper for 409, so the response is built here.
     */
    private static WebApplicationException conflict(final RuntimeException e) {
        return new WebApplicationException(Response.status(Response.Status.CONFLICT)
                .entity(APIErrorDTO.builder()
                        .status(Response.Status.CONFLICT)
                        .message(e.getMessage())
                        .build())
                .type(JSON_UTF8_TYPE)
                .build());
    }
}
