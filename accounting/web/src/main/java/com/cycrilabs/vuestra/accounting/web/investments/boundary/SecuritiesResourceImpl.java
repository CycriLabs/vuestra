package com.cycrilabs.vuestra.accounting.web.investments.boundary;

import static com.cycrilabs.vuestra.jax.rs.ext.MediaType.JSON_UTF8_TYPE;

import java.util.Date;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ServiceUnavailableException;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.MissingExchangeRateException;
import com.cycrilabs.vuestra.accounting.api.investments.boundary.SecuritiesService;
import com.cycrilabs.vuestra.accounting.api.investments.boundary.SecurityPriceSyncService;
import com.cycrilabs.vuestra.accounting.api.investments.entity.CreateSecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.InvalidInvestmentException;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityIconDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SetSecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SyncSecurityPricesDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.UpdateSecurityDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.boundary.MarketDataService;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.MarketDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.SecurityFundamentalsDTO;
import com.cycrilabs.vuestra.accounting.client.rest.investments.boundary.SecuritiesResource;
import com.cycrilabs.vuestra.accounting.client.rest.investments.entity.PeriodParamDTO;
import com.cycrilabs.vuestra.accounting.client.rest.investments.entity.SecuritiesFilterParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.params.ExecutionParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

@RequiredArgsConstructor
@RequestScoped
public class SecuritiesResourceImpl implements SecuritiesResource {
    /**
     * Icons change rarely; browsers may keep them for a day.
     */
    private static final String ICON_CACHE_CONTROL = "public, max-age=86400";

    private final SecuritiesService controller;
    private final MarketDataService marketData;
    private final SecurityPriceSyncService priceSync;

    @Override
    public SecurityDTO create(final CreateSecurityDTO payload) {
        try {
            return controller.create(payload);
        } catch (final InvalidInvestmentException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public Response update(final UUID id, final UpdateSecurityDTO payload) {
        try {
            controller.update(id, payload);
            return Response.noContent().build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public Response delete(final UUID id) {
        try {
            controller.delete(id);
            return Response.noContent().build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final InvalidInvestmentException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public ListDTO<SecurityDTO> read(final SecuritiesFilterParamDTO filter) {
        return controller.read(filter.getSearch());
    }

    @Override
    public SecurityDTO read(final UUID id) {
        try {
            return controller.read(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public Response readIcon(final UUID id) {
        try {
            final SecurityIconDTO icon = controller.readIcon(id);
            return Response.ok(icon.getContent(), icon.getMediaType())
                    .header(HttpHeaders.CACHE_CONTROL, ICON_CACHE_CONTROL)
                    .lastModified(Date.from(icon.getRetrievedAt()))
                    .build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public Response synchronizePrices(final SyncSecurityPricesDTO payload,
            final ExecutionParamDTO executionParams) {
        try {
            final SecurityPriceSyncDTO run = priceSync.synchronize(payload);
            return run == null
                   ? Response.noContent().build()
                   : Response.accepted(run).build();
        } catch (final SecurityPriceSyncInProgressException e) {
            // jax-rs-ext has no mapper for 409, so the response is built here
            return Response.status(Response.Status.CONFLICT)
                    .entity(APIErrorDTO.builder()
                            .status(Response.Status.CONFLICT)
                            .message(e.getMessage())
                            .build())
                    .type(JSON_UTF8_TYPE)
                    .build();
        } catch (final MarketDataUnavailableException e) {
            throw new ServiceUnavailableException(e.getMessage());
        }
    }

    @Override
    public SecurityPriceSyncDTO readPriceSync() {
        try {
            return priceSync.read();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public SecurityPriceDTO setPrice(final UUID id, final SetSecurityPriceDTO payload) {
        try {
            return controller.setPrice(id, payload);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final MissingExchangeRateException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public ListDTO<SecurityPriceDTO> readPrices(final UUID id, final PeriodParamDTO period) {
        try {
            return controller.readPrices(id, period.getStartDate(), period.getEndDate());
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public SecurityFundamentalsDTO readFundamentals(final UUID id) {
        try {
            return marketData.readFundamentals(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final MarketDataUnavailableException e) {
            throw new ServiceUnavailableException(e.getMessage());
        }
    }
}
