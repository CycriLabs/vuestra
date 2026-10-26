package com.cycrilabs.vuestra.orchestrator.web.business.command.accounting.boundary;

import static com.cycrilabs.vuestra.jax.rs.ext.MediaType.JSON_UTF8_TYPE;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.ServiceUnavailableException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.SyncEarningsDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.EarningsCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.EarningsCommandResource;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

@RequiredArgsConstructor
@RequestScoped
public class EarningsCommandResourceImpl implements EarningsCommandResource {
    private final EarningsCommandService service;

    @Override
    public ProcessResponseDTO<EarningsSyncDTO> synchronize(
            final ProcessRequestDTO<SyncEarningsDTO> request) {
        try {
            return service.synchronize(request);
        } catch (final EarningsSyncInProgressException e) {
            // jax-rs-ext has no mapper for 409, so the response is built here
            throw new WebApplicationException(Response.status(Response.Status.CONFLICT)
                    .entity(APIErrorDTO.builder()
                            .status(Response.Status.CONFLICT)
                            .message(e.getMessage())
                            .build())
                    .type(JSON_UTF8_TYPE)
                    .build());
        } catch (final EarningsDataUnavailableException e) {
            throw new ServiceUnavailableException(e.getMessage());
        }
    }
}
