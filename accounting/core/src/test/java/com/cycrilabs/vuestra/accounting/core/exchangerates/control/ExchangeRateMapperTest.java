package com.cycrilabs.vuestra.accounting.core.exchangerates.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSource;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SetExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.core.exchangerates.entity.ExchangeRate;

class ExchangeRateMapperTest {
    private static final LocalDate DAY = LocalDate.of(2026, 10, 16);

    private final ExchangeRateMapper mapper = new ExchangeRateMapperImpl();

    @Test
    void mapsTheRateWithItsSource() {
        final ExchangeRate entity = new ExchangeRate();
        entity.setId(UUID.randomUUID());
        entity.setFromCurrency("EUR");
        entity.setToCurrency("USD");
        entity.setDate(DAY);
        entity.setRate(new BigDecimal("1.1253"));
        entity.setSource(ExchangeRateSource.SYNCHRONIZED);

        final ExchangeRateDTO dto = mapper.toDTO(entity);

        assertThat(dto.getId()).isEqualTo(entity.getId());
        assertThat(dto.getFromCurrency()).isEqualTo("EUR");
        assertThat(dto.getToCurrency()).isEqualTo("USD");
        assertThat(dto.getDate()).isEqualTo(DAY);
        assertThat(dto.getRate()).isEqualByComparingTo("1.1253");
        assertThat(dto.getSource()).isEqualTo(ExchangeRateSource.SYNCHRONIZED);
    }

    @Test
    void mapsTheRateToSetWithoutIdAndSource() {
        final SetExchangeRateDTO payload = new SetExchangeRateDTO();
        payload.setFromCurrency("EUR");
        payload.setToCurrency("CHF");
        payload.setDate(DAY);
        payload.setRate(new BigDecimal("0.9305"));

        final ExchangeRate entity = mapper.fromDTO(payload);

        assertThat(entity.getId()).isNull();
        assertThat(entity.getSource()).isNull();
        assertThat(entity.getFromCurrency()).isEqualTo("EUR");
        assertThat(entity.getToCurrency()).isEqualTo("CHF");
        assertThat(entity.getDate()).isEqualTo(DAY);
        assertThat(entity.getRate()).isEqualByComparingTo("0.9305");
    }
}
