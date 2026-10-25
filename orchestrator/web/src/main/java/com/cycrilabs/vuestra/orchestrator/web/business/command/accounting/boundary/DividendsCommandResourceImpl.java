package com.cycrilabs.vuestra.orchestrator.web.business.command.accounting.boundary;

import static com.cycrilabs.vuestra.jax.rs.ext.MediaType.JSON_UTF8_TYPE;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.ServiceUnavailableException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.SyncDividendsDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.DividendsCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.DividendsCommandResource;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

@RequiredArgsConstructor
@RequestScoped
public class DividendsCommandResourceImpl implements DividendsCommandResource {
    private final DividendsCommandService service;

    @Override
    public ProcessResponseDTO<DividendSyncDTO> synchronize(
            final ProcessRequestDTO<SyncDividendsDTO> request) {
        try {
            return service.synchronize(request);
        } catch (final DividendSyncInProgressException e) {
            // jax-rs-ext has no mapper for 409, so the response is built here
            throw new WebApplicationException(Response.status(Response.Status.CONFLICT)
                    .entity(APIErrorDTO.builder()
                            .status(Response.Status.CONFLICT)
                            .message(e.getMessage())
                            .build())
                    .type(JSON_UTF8_TYPE)
                    .build());
        } catch (final DividendDataUnavailableException e) {
            throw new ServiceUnavailableException(e.getMessage());
        }
    }
}
