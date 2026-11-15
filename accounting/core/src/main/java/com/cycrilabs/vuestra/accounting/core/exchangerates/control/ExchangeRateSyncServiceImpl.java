package com.cycrilabs.vuestra.accounting.core.exchangerates.control;

import java.time.LocalDate;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.boundary.ExchangeRateSyncService;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncTrigger;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SyncExchangeRatesDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@RequestScoped
public class ExchangeRateSyncServiceImpl implements ExchangeRateSyncService {
    private final ExchangeRateSynchronizer synchronizer;
    private final ExchangeRateProviders providers;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    public ExchangeRateSyncDTO synchronize(final SyncExchangeRatesDTO payload) {
        final LocalDate today = LocalDate.now();
        final LocalDate endDate = payload == null || payload.getEndDate() == null
                                  ? today
                                  : payload.getEndDate();
        final LocalDate startDate = payload == null || payload.getStartDate() == null
                                    ? synchronizer.defaultStartDate(endDate)
                                    : payload.getStartDate();
        ExchangeRateValidator.validateSyncRange(startDate, endDate, today);
        providers.require();
        if (requestExecutionContext.isValidateOnly()) {
            if (synchronizer.isRunning()) {
                throw new ExchangeRateSyncInProgressException();
            }
            return null;
        }
        return synchronizer.run(trigger(payload), startDate, endDate);
    }

    @Override
    public ExchangeRateSyncDTO read() throws DataNotFoundException {
        return synchronizer.current()
                .orElseThrow(() -> new DataNotFoundException(
                        "No exchange-rate synchronization was started yet"));
    }

    private static ExchangeRateSyncTrigger trigger(final SyncExchangeRatesDTO payload) {
        return payload == null || payload.getTrigger() == null
               ? ExchangeRateSyncTrigger.MANUAL
               : payload.getTrigger();
    }
}
