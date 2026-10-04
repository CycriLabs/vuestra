package com.cycrilabs.vuestra.accounting.core.investments.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.core.investments.control.CostBasisStrategy.CostTrade;
import com.cycrilabs.vuestra.accounting.core.investments.control.CostBasisStrategy.Position;

class WeightedAverageCostBasisTest {
    private static final LocalDate DAY = LocalDate.of(2026, 3, 2);

    private static CostTrade trade(final String qty, final String value, final String fee) {
        return new CostTrade(DAY, new BigDecimal(qty), new BigDecimal(value), new BigDecimal(fee));
    }

    @Test
    void averagesTheCostOfBuysAndRealizesGainsOfSells() {
        final Position position = new WeightedAverageCostBasis().calculate(List.of(
                trade("10", "1000", "10"),
                trade("10", "1200", "10"),
                // sells half of the position: average cost 111 per unit
                trade("-10", "1500", "5")));

        assertThat(position.qty()).isEqualByComparingTo("10");
        assertThat(position.costBasis()).isEqualByComparingTo("1110");
        assertThat(position.realizedGain()).isEqualByComparingTo("385");
    }

    @Test
    void closedPositionsHaveNoCost() {
        final Position position = new WeightedAverageCostBasis().calculate(List.of(
                trade("5", "500", "0"),
                trade("-5", "450", "0")));

        assertThat(position.qty()).isEqualByComparingTo("0");
        assertThat(position.costBasis()).isEqualByComparingTo("0");
        assertThat(position.realizedGain()).isEqualByComparingTo("-50");
    }
}
