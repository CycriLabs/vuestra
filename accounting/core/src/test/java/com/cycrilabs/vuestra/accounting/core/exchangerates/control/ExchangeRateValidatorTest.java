package com.cycrilabs.vuestra.accounting.core.exchangerates.control;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRatesFilterDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.InvalidExchangeRateException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SetExchangeRateDTO;
import com.cycrilabs.vuestra.service.api.common.SortOrder;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;

class ExchangeRateValidatorTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 10, 16);

    private static SetExchangeRateDTO rate(final String from, final String to) {
        final SetExchangeRateDTO rate = new SetExchangeRateDTO();
        rate.setFromCurrency(from);
        rate.setToCurrency(to);
        rate.setDate(TODAY);
        rate.setRate(new BigDecimal("1.1208"));
        return rate;
    }

    private static SortRequestDTO sort(final String field) {
        return SortRequestDTO.builder().field(field).order(SortOrder.DESC).build();
    }

    @Test
    void requiresTwoDifferentCurrencies() {
        assertThatCode(() -> ExchangeRateValidator.validate(rate("EUR", "USD")))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> ExchangeRateValidator.validate(rate("EUR", "EUR")))
                .isInstanceOf(InvalidExchangeRateException.class)
                .hasMessageContaining("two different currencies");
    }

    @Test
    void acceptsAFilterWithADateRangeAndKnownSortFields() {
        final ExchangeRatesFilterDTO filter = ExchangeRatesFilterDTO.builder()
                .startDate(TODAY.minusDays(7))
                .endDate(TODAY)
                .sort(List.of(sort("date"), sort("rate"), sort("fromCurrency"),
                        sort("toCurrency"), sort("source")))
                .build();

        assertThatCode(() -> ExchangeRateValidator.validate(filter)).doesNotThrowAnyException();
        assertThatCode(() -> ExchangeRateValidator.validate(ExchangeRatesFilterDTO.builder()
                .startDate(TODAY)
                .endDate(TODAY)
                .build())).doesNotThrowAnyException();
    }

    @Test
    void rejectsAFilterStartingAfterItsEnd() {
        final ExchangeRatesFilterDTO filter = ExchangeRatesFilterDTO.builder()
                .startDate(TODAY)
                .endDate(TODAY.minusDays(1))
                .build();

        assertThatThrownBy(() -> ExchangeRateValidator.validate(filter))
                .isInstanceOf(InvalidExchangeRateException.class)
                .hasMessageContaining("start date");
    }

    @Test
    void rejectsUnknownSortFields() {
        final ExchangeRatesFilterDTO filter = ExchangeRatesFilterDTO.builder()
                .sort(List.of(sort("date"), sort("creator")))
                .build();

        assertThatThrownBy(() -> ExchangeRateValidator.validate(filter))
                .isInstanceOf(InvalidExchangeRateException.class)
                .hasMessageContaining("creator");
    }

    @Test
    void acceptsASyncRangeUpToToday() {
        assertThatCode(() -> ExchangeRateValidator.validateSyncRange(TODAY.minusDays(7), TODAY,
                TODAY)).doesNotThrowAnyException();
        assertThatCode(() -> ExchangeRateValidator.validateSyncRange(TODAY, TODAY, TODAY))
                .doesNotThrowAnyException();
    }

    @Test
    void rejectsAnInvalidSyncRange() {
        assertThatThrownBy(() -> ExchangeRateValidator.validateSyncRange(TODAY,
                TODAY.minusDays(1), TODAY))
                .isInstanceOf(InvalidExchangeRateException.class)
                .hasMessageContaining("start date");
        assertThatThrownBy(() -> ExchangeRateValidator.validateSyncRange(TODAY,
                TODAY.plusDays(1), TODAY))
                .isInstanceOf(InvalidExchangeRateException.class)
                .hasMessageContaining("future");
    }
}
