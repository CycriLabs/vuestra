package com.cycrilabs.vuestra.accounting.web.watchlist.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.watchlist.boundary.WatchlistService;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.AddWatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.client.rest.watchlist.boundary.WatchlistResource;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class WatchlistResourceImpl implements WatchlistResource {
    private final WatchlistService controller;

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
}
