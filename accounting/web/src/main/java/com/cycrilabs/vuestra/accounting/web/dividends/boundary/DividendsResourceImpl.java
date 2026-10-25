package com.cycrilabs.vuestra.accounting.web.dividends.boundary;

import static com.cycrilabs.vuestra.jax.rs.ext.MediaType.JSON_UTF8_TYPE;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ServiceUnavailableException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.dividends.boundary.DividendSyncService;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.SyncDividendsDTO;
import com.cycrilabs.vuestra.accounting.client.rest.dividends.boundary.DividendsResource;
import com.cycrilabs.vuestra.jax.rs.ext.params.ExecutionParamDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

@RequiredArgsConstructor
@RequestScoped
public class DividendsResourceImpl implements DividendsResource {
    private final DividendSyncService sync;

    @Override
    public Response synchronize(final SyncDividendsDTO payload,
            final ExecutionParamDTO executionParams) {
        try {
            final DividendSyncDTO run = sync.synchronize(payload);
            return run == null
                   ? Response.noContent().build()
                   : Response.accepted(run).build();
        } catch (final DividendSyncInProgressException e) {
            // jax-rs-ext has no mapper for 409, so the response is built here
            return Response.status(Response.Status.CONFLICT)
                    .entity(APIErrorDTO.builder()
                            .status(Response.Status.CONFLICT)
                            .message(e.getMessage())
                            .build())
                    .type(JSON_UTF8_TYPE)
                    .build();
        } catch (final DividendDataUnavailableException e) {
            throw new ServiceUnavailableException(e.getMessage());
        }
    }

    @Override
    public DividendSyncDTO readSync() {
        try {
            return sync.read();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }
}
