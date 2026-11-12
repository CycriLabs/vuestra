package com.cycrilabs.vuestra.accounting.core.valuations.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.valuations.entity.UpdateValuationDTO;
import com.cycrilabs.vuestra.accounting.core.valuations.entity.Valuation;

class ValuationMapperTest {
    private final ValuationMapper mapper = new ValuationMapperImpl();

    @Test
    void changesOnlyTheGivenFields() {
        final Valuation valuation = new Valuation();
        valuation.setDate(LocalDate.of(2026, 1, 31));
        valuation.setAmount(new BigDecimal("1000.00"));
        valuation.setName("Flat");
        valuation.setNotes("Estimate");
        final UpdateValuationDTO update = new UpdateValuationDTO();
        update.setAmount(new BigDecimal("1100.00"));
        update.setNotes("");

        mapper.patchDTO(update, valuation);

        assertThat(valuation.getDate()).isEqualTo(LocalDate.of(2026, 1, 31));
        assertThat(valuation.getAmount()).isEqualByComparingTo("1100.00");
        assertThat(valuation.getName()).isEqualTo("Flat");
        assertThat(valuation.getNotes()).isEmpty();
    }
}
