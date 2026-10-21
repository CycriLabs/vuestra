package com.cycrilabs.vuestra.accounting.web.investments.boundary;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.ws.rs.core.Response;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.investments.boundary.SecurityPriceSyncService;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SyncSecurityPricesDTO;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

class SecuritiesResourceImplTest {
    @Test
    void synchronizePricesWhileRunInProgressAnswersConflict() {
        final SecurityPriceSyncService priceSync = new SecurityPriceSyncService() {
            @Override
            public SecurityPriceSyncDTO synchronize(final SyncSecurityPricesDTO payload) {
                throw new SecurityPriceSyncInProgressException();
            }

            @Override
            public SecurityPriceSyncDTO read() {
                throw new UnsupportedOperationException();
            }
        };
        final SecuritiesResourceImpl resource = new SecuritiesResourceImpl(null, null, priceSync);

        try (final Response response = resource.synchronizePrices(null, null)) {
            assertThat(response.getStatus()).isEqualTo(Response.Status.CONFLICT.getStatusCode());
            assertThat(response.getEntity()).isInstanceOfSatisfying(APIErrorDTO.class, error -> {
                assertThat(error.getStatusCode()).isEqualTo(409);
                assertThat(error.getFamily()).isEqualTo(Response.Status.Family.CLIENT_ERROR);
                assertThat(error.getMessage())
                        .isEqualTo("A security-price synchronization is already running");
            });
        }
    }
}
