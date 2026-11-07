package com.cycrilabs.vuestra.orchestrator.web.business.query.floorplans.boundary;

import jakarta.annotation.security.PermitAll;
import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary.CalendarFeedQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.CalendarFeedsResource;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
@PermitAll
public class CalendarFeedsResourceImpl implements CalendarFeedsResource {
    /**
     * The feed is personal and changes with every booking, so shared caches must not keep it.
     */
    private static final String CACHE_CONTROL = "private, no-cache";

    private final CalendarFeedQueryService service;

    @Override
    public Response read(final String token) {
        try {
            return Response.ok(service.readFeed(token), CalendarResponses.MEDIA_TYPE)
                    .header(HttpHeaders.CACHE_CONTROL, CACHE_CONTROL)
                    .build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }
}
