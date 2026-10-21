package com.cycrilabs.vuestra.orchestrator.web.business.command.accounting.boundary;

import static com.cycrilabs.vuestra.jax.rs.ext.MediaType.JSON_UTF8_TYPE;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.ServiceUnavailableException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.investments.entity.CreateSecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SetSecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SyncSecurityPricesDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.UpdateSecurityDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.MarketDataUnavailableException;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.SecuritiesCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.SecuritiesCommandResource;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

@RequiredArgsConstructor
@RequestScoped
public class SecuritiesCommandResourceImpl implements SecuritiesCommandResource {
    private final SecuritiesCommandService service;

    @Override
    public ProcessResponseDTO<SecurityDTO> create(
            final ProcessRequestDTO<CreateSecurityDTO> request) {
        return service.create(request);
    }

    @Override
    public ProcessResponseDTO<Void> update(final UUID id,
            final ProcessRequestDTO<UpdateSecurityDTO> request) {
        return service.update(id, request);
    }

    @Override
    public ProcessResponseDTO<Void> delete(final UUID id,
            final ProcessRequestDTO<EmptyDataDTO> request) {
        return service.delete(id, request);
    }

    @Override
    public ProcessResponseDTO<SecurityPriceDTO> setPrice(final UUID id,
            final ProcessRequestDTO<SetSecurityPriceDTO> request) {
        return service.setPrice(id, request);
    }

    @Override
    public ProcessResponseDTO<SecurityPriceSyncDTO> synchronizePrices(
            final ProcessRequestDTO<SyncSecurityPricesDTO> request) {
        try {
            return service.synchronizePrices(request);
        } catch (final SecurityPriceSyncInProgressException e) {
            // jax-rs-ext has no mapper for 409, so the response is built here
            throw new WebApplicationException(Response.status(Response.Status.CONFLICT)
                    .entity(APIErrorDTO.builder()
                            .status(Response.Status.CONFLICT)
                            .message(e.getMessage())
                            .build())
                    .type(JSON_UTF8_TYPE)
                    .build());
        } catch (final MarketDataUnavailableException e) {
            throw new ServiceUnavailableException(e.getMessage());
        }
    }
}
