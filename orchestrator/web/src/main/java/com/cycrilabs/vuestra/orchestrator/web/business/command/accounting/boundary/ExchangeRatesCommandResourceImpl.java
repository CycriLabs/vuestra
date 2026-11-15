package com.cycrilabs.vuestra.orchestrator.web.business.command.accounting.boundary;

import static com.cycrilabs.vuestra.jax.rs.ext.MediaType.JSON_UTF8_TYPE;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ServiceUnavailableException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncUnavailableException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.InvalidExchangeRateException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SetExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SyncExchangeRatesDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.ExchangeRatesCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.ExchangeRatesCommandResource;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

@RequiredArgsConstructor
@RequestScoped
public class ExchangeRatesCommandResourceImpl implements ExchangeRatesCommandResource {
    private final ExchangeRatesCommandService service;

    @Override
    public ProcessResponseDTO<ExchangeRateDTO> set(
            final ProcessRequestDTO<SetExchangeRateDTO> request) {
        return service.set(request);
    }

    @Override
    public ProcessResponseDTO<Void> delete(final UUID id,
            final ProcessRequestDTO<EmptyDataDTO> request) {
        return service.delete(id, request);
    }

    @Override
    public ExchangeRateSyncDTO synchronize(final SyncExchangeRatesDTO request) {
        try {
            return service.synchronize(request);
        } catch (final InvalidExchangeRateException e) {
            throw new BadRequestException(e.getMessage());
        } catch (final ExchangeRateSyncInProgressException e) {
            // jax-rs-ext has no mapper for 409, so the response is built here
            throw new WebApplicationException(Response.status(Response.Status.CONFLICT)
                    .entity(APIErrorDTO.builder()
                            .status(Response.Status.CONFLICT)
                            .message(e.getMessage())
                            .build())
                    .type(JSON_UTF8_TYPE)
                    .build());
        } catch (final ExchangeRateSyncUnavailableException e) {
            throw new ServiceUnavailableException(e.getMessage());
        }
    }
}
