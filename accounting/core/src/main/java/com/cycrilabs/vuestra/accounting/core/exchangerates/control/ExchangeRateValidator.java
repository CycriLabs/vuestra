package com.cycrilabs.vuestra.accounting.core.exchangerates.control;

import java.time.LocalDate;
import java.util.Set;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRatesFilterDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.InvalidExchangeRateException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SetExchangeRateDTO;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;

/**
 * Validates the domain rules of exchange rates that bean validation does not cover.
 */
public final class ExchangeRateValidator {
    static final Set<String> SORT_FIELDS = Set.of(ExchangeRatesFilterDTO.SORT_FROM_CURRENCY,
            ExchangeRatesFilterDTO.SORT_TO_CURRENCY, ExchangeRatesFilterDTO.SORT_DATE,
            ExchangeRatesFilterDTO.SORT_RATE, ExchangeRatesFilterDTO.SORT_SOURCE);

    private ExchangeRateValidator() {
    }

    /**
     * @throws InvalidExchangeRateException if both currencies are the same
     */
    public static void validate(final SetExchangeRateDTO payload) {
        if (payload.getFromCurrency().equals(payload.getToCurrency())) {
            throw new InvalidExchangeRateException(
                    "An exchange rate needs two different currencies");
        }
    }

    /**
     * @throws InvalidExchangeRateException if the start date is after the end date or a sort
     *         field is unknown
     */
    public static void validate(final ExchangeRatesFilterDTO filter) {
        validateRange(filter.getStartDate(), filter.getEndDate());
        if (filter.getSort() == null) {
            return;
        }
        for (final SortRequestDTO sort : filter.getSort()) {
            if (!SORT_FIELDS.contains(sort.getField())) {
                throw new InvalidExchangeRateException("Exchange rates cannot be sorted by "
                        + sort.getField() + "; supported fields are fromCurrency, toCurrency, "
                        + "date, rate and source");
            }
        }
    }

    /**
     * @throws InvalidExchangeRateException if the start date is after the end date or the end
     *         date is after today
     */
    public static void validateSyncRange(final LocalDate startDate, final LocalDate endDate,
            final LocalDate today) {
        validateRange(startDate, endDate);
        if (endDate.isAfter(today)) {
            throw new InvalidExchangeRateException(
                    "The end date of a synchronization must not be in the future");
        }
    }

    private static void validateRange(final LocalDate startDate, final LocalDate endDate) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new InvalidExchangeRateException(
                    "The start date must not be after the end date");
        }
    }
}
