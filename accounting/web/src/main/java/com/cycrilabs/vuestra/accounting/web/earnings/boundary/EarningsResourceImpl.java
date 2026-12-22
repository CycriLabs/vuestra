package com.cycrilabs.vuestra.accounting.web.earnings.boundary;

import static com.cycrilabs.vuestra.jax.rs.ext.MediaType.JSON_UTF8_TYPE;

import java.util.List;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ServiceUnavailableException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.earnings.boundary.EarningsService;
import com.cycrilabs.vuestra.accounting.api.earnings.boundary.EarningsSyncService;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsCalendarDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.SyncEarningsDTO;
import com.cycrilabs.vuestra.accounting.client.rest.earnings.boundary.EarningsResource;
import com.cycrilabs.vuestra.accounting.client.rest.earnings.entity.EarningsCalendarParamDTO;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.jax.rs.ext.params.ExecutionParamDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

@RequiredArgsConstructor
@RequestScoped
public class EarningsResourceImpl implements EarningsResource {
    /**
     * The standalone resources know nothing about the user's person and organizations, so they
     * only see accounts visible to all authenticated users; the platform uses the orchestrator.
     */
    private static final AccessContext ACCESS_CONTEXT = AccessContext.of(null, List.of());
    private final EarningsService service;
    private final EarningsSyncService sync;

    @Override
    public EarningsCalendarDTO calendar(final EarningsCalendarParamDTO params) {
        try {
            return service.calendar(params.toFilter(), ACCESS_CONTEXT);
        } catch (final IllegalArgumentException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public Response synchronize(final SyncEarningsDTO payload,
            final ExecutionParamDTO executionParams) {
        try {
            final EarningsSyncDTO run = sync.synchronize(payload);
            return run == null
                   ? Response.noContent().build()
                   : Response.ok(run).build();
        } catch (final EarningsSyncInProgressException e) {
            // jax-rs-ext has no mapper for 409, so the response is built here
            return Response.status(Response.Status.CONFLICT)
                    .entity(APIErrorDTO.builder()
                            .status(Response.Status.CONFLICT)
                            .message(e.getMessage())
                            .build())
                    .type(JSON_UTF8_TYPE)
                    .build();
        } catch (final EarningsDataUnavailableException e) {
            throw new ServiceUnavailableException(e.getMessage());
        }
    }

    @Override
    public EarningsSyncDTO readSync() {
        try {
            return sync.read();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }
}
