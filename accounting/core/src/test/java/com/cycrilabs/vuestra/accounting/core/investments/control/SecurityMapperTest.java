package com.cycrilabs.vuestra.accounting.core.investments.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.investments.entity.CreateSecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.UpdateSecurityDTO;
import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetClass;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.accounting.core.investments.entity.SecurityPrice;

class SecurityMapperTest {
    private static final LocalDate DAY = LocalDate.of(2026, 10, 5);
    private static final Instant PRICE_TIME = Instant.parse("2026-10-05T15:30:00Z");

    private final SecurityMapper mapper = new SecurityMapperImpl();

    private static Security security() {
        final Security security = new Security();
        security.setId(UUID.randomUUID());
        security.setTicker("SAP");
        security.setName("SAP SE");
        security.setExchangeOperatingMic("XETR");
        security.setCurrency("EUR");
        return security;
    }

    private static SecurityPrice price(final Security security) {
        final SecurityPrice price = new SecurityPrice();
        price.setSecurity(security);
        price.setDate(DAY);
        price.setPrice(new BigDecimal("197.28"));
        price.setCurrency("EUR");
        price.setPriceTime(PRICE_TIME);
        price.setSource("yfinance");
        return price;
    }

    @Test
    void mapsTheSecurityWithItsLatestPrice() {
        final Security security = security();

        final SecurityDTO dto = mapper.toDTO(security, price(security));

        assertThat(dto.getId()).isEqualTo(security.getId());
        assertThat(dto.getTicker()).isEqualTo("SAP");
        assertThat(dto.getExchangeOperatingMic()).isEqualTo("XETR");
        assertThat(dto.getLatestPrice()).isEqualByComparingTo("197.28");
        assertThat(dto.getLatestPriceDate()).isEqualTo(DAY);
        assertThat(dto.getLatestPriceTime()).isEqualTo(PRICE_TIME);
        assertThat(dto.getLatestPriceSource()).isEqualTo("yfinance");
    }

    @Test
    void mapsTheSecurityWithoutAPrice() {
        final SecurityDTO dto = mapper.toDTO(security(), null);

        assertThat(dto.getTicker()).isEqualTo("SAP");
        assertThat(dto.getLatestPrice()).isNull();
        assertThat(dto.getLatestPriceDate()).isNull();
        assertThat(dto.getLatestPriceTime()).isNull();
        assertThat(dto.getLatestPriceSource()).isNull();
    }

    @Test
    void mapsThePriceWithTheIdOfItsSecurity() {
        final Security security = security();

        final SecurityPriceDTO dto = mapper.toDTO(price(security));

        assertThat(dto.getSecurityId()).isEqualTo(security.getId());
        assertThat(dto.getDate()).isEqualTo(DAY);
        assertThat(dto.getPrice()).isEqualByComparingTo("197.28");
        assertThat(dto.getCurrency()).isEqualTo("EUR");
        assertThat(dto.getPriceTime()).isEqualTo(PRICE_TIME);
        assertThat(dto.getSource()).isEqualTo("yfinance");
    }

    @Test
    void mapsWhetherTheSecurityHasAnIcon() {
        final Security security = security();

        assertThat(mapper.toDTO(security, price(security), true).getHasIcon()).isTrue();
        assertThat(mapper.toDTO(security, null, null).getHasIcon()).isNull();
    }

    @Test
    void mapsANewSecurityWithoutTheTicker() {
        final CreateSecurityDTO create = new CreateSecurityDTO();
        create.setTicker(" sap ");
        create.setName("SAP SE");
        create.setExchangeOperatingMic("XETR");
        create.setCountryCode("DE");
        create.setCurrency("EUR");
        create.setIsin("");
        create.setAssetClass(AssetClass.EQUITY);

        final Security security = mapper.fromDTO(create);

        assertThat(security.getTicker()).isNull();
        assertThat(security.getName()).isEqualTo("SAP SE");
        assertThat(security.getExchangeOperatingMic()).isEqualTo("XETR");
        assertThat(security.getCountryCode()).isEqualTo("DE");
        assertThat(security.getCurrency()).isEqualTo("EUR");
        assertThat(security.getIsin()).isNull();
        assertThat(security.getAssetClass()).isEqualTo(AssetClass.EQUITY);
    }

    @Test
    void changesOnlyTheGivenFields() {
        final Security security = security();
        security.setCountryCode("DE");
        security.setIsin("DE0007164600");
        final UpdateSecurityDTO update = new UpdateSecurityDTO();
        update.setName("SAP");

        mapper.patchEntity(update, security);

        assertThat(security.getName()).isEqualTo("SAP");
        assertThat(security.getCountryCode()).isEqualTo("DE");
        assertThat(security.getIsin()).isEqualTo("DE0007164600");
    }

    @Test
    void removesTheIsinIfItIsEmpty() {
        final Security security = security();
        security.setIsin("DE0007164600");
        final UpdateSecurityDTO update = new UpdateSecurityDTO();
        update.setIsin("");

        mapper.patchEntity(update, security);

        assertThat(security.getIsin()).isNull();
    }
}
