package com.cycrilabs.vuestra.orchestrator.web.business.query.accounting.boundary;

import java.util.Date;
import java.util.UUID;

import jakarta.annotation.security.PermitAll;
import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityIconDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.SecuritiesQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.SecurityIconsResource;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
@PermitAll
public class SecurityIconsResourceImpl implements SecurityIconsResource {
    /**
     * Icons change rarely; browsers may keep them for a day.
     */
    private static final String CACHE_CONTROL = "public, max-age=86400";

    private final SecuritiesQueryService service;

    @Override
    public Response read(final UUID id) {
        try {
            final SecurityIconDTO icon = service.readIcon(id);
            return Response.ok(icon.getContent(), icon.getMediaType())
                    .header(HttpHeaders.CACHE_CONTROL, CACHE_CONTROL)
                    .lastModified(Date.from(icon.getRetrievedAt()))
                    .build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }
}
