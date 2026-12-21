package com.cycrilabs.vuestra.accounting.core.investments.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.investments.entity.CreateTradeDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.PositionDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.TradeDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.TradeType;
import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetClass;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Trade;

class TradeMapperTest {
    private static final LocalDate DAY = LocalDate.of(2026, 10, 5);

    private final TradeMapper mapper = new TradeMapperImpl();

    private static Security security() {
        final Security security = new Security();
        security.setId(UUID.randomUUID());
        security.setTicker("SAP");
        security.setName("SAP SE");
        security.setIsin("DE0007164600");
        security.setAssetClass(AssetClass.EQUITY);
        security.setCurrency("EUR");
        return security;
    }

    @Test
    void mapsASaleWithPositiveQuantityAndValue() {
        final Security security = security();
        final Trade trade = new Trade();
        trade.setId(UUID.randomUUID());
        trade.setType(TradeType.SELL);
        trade.setSecurity(security);
        trade.setDate(DAY);
        trade.setQty(new BigDecimal("-2"));
        trade.setPrice(new BigDecimal("197.28"));
        trade.setValue(new BigDecimal("-394.56"));
        trade.setFee(new BigDecimal("1.00"));
        trade.setAmount(new BigDecimal("393.56"));
        trade.setCurrency("EUR");
        trade.setName("Sell 2 SAP");
        trade.setNotes("Rebalancing");
        final UUID accountId = UUID.randomUUID();

        final TradeDTO dto = mapper.toDTO(trade, accountId, true);

        assertThat(dto.getId()).isEqualTo(trade.getId());
        assertThat(dto.getAccountId()).isEqualTo(accountId);
        assertThat(dto.getSecurityId()).isEqualTo(security.getId());
        assertThat(dto.getTicker()).isEqualTo("SAP");
        assertThat(dto.getIsin()).isEqualTo("DE0007164600");
        assertThat(dto.getHasIcon()).isTrue();
        assertThat(dto.getType()).isEqualTo(TradeType.SELL);
        assertThat(dto.getDate()).isEqualTo(DAY);
        assertThat(dto.getQty()).isEqualByComparingTo("2");
        assertThat(dto.getPrice()).isEqualByComparingTo("197.28");
        assertThat(dto.getValue()).isEqualByComparingTo("394.56");
        assertThat(dto.getFee()).isEqualByComparingTo("1.00");
        assertThat(dto.getAmount()).isEqualByComparingTo("393.56");
        assertThat(dto.getCurrency()).isEqualTo("EUR");
        assertThat(dto.getName()).isEqualTo("Sell 2 SAP");
        assertThat(dto.getNotes()).isEqualTo("Rebalancing");
    }

    @Test
    void mapsTheGivenFieldsOfANewTrade() {
        final CreateTradeDTO create = new CreateTradeDTO();
        create.setSecurityId(UUID.randomUUID());
        create.setType(TradeType.BUY);
        create.setDate(DAY);
        create.setQty(new BigDecimal("2"));
        create.setPrice(new BigDecimal("197.28"));
        create.setFee(new BigDecimal("1.00"));
        create.setNotes("Savings plan");
        create.setTagIds(Set.of(UUID.randomUUID()));

        final Trade trade = mapper.fromDTO(create);

        assertThat(trade.getType()).isEqualTo(TradeType.BUY);
        assertThat(trade.getDate()).isEqualTo(DAY);
        assertThat(trade.getPrice()).isEqualByComparingTo("197.28");
        assertThat(trade.getNotes()).isEqualTo("Savings plan");
        assertThat(trade.getSecurity()).isNull();
        assertThat(trade.getQty()).isNull();
        assertThat(trade.getFee()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void mapsTheSecurityOfAPosition() {
        final Security security = security();

        final PositionDTO dto = mapper.toPosition(security, false);

        assertThat(dto.getSecurityId()).isEqualTo(security.getId());
        assertThat(dto.getTicker()).isEqualTo("SAP");
        assertThat(dto.getName()).isEqualTo("SAP SE");
        assertThat(dto.getIsin()).isEqualTo("DE0007164600");
        assertThat(dto.getAssetClass()).isEqualTo(AssetClass.EQUITY);
        assertThat(dto.getHasIcon()).isFalse();
        assertThat(dto.getQty()).isNull();
    }
}
