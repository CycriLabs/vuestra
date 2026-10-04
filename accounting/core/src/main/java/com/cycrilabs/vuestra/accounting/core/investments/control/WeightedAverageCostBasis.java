package com.cycrilabs.vuestra.accounting.core.investments.control;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.List;

import com.cycrilabs.vuestra.accounting.api.shared.entity.Money;

/**
 * Weighted average cost basis: buys add their value and fees to the cost; sells remove the
 * average cost of the sold quantity and realize the difference to their proceeds.
 */
public class WeightedAverageCostBasis implements CostBasisStrategy {
    @Override
    public Position calculate(final List<CostTrade> trades) {
        BigDecimal qty = BigDecimal.ZERO;
        BigDecimal cost = BigDecimal.ZERO;
        BigDecimal realized = BigDecimal.ZERO;
        for (final CostTrade trade : trades) {
            if (trade.qty().signum() > 0) {
                qty = qty.add(trade.qty());
                cost = cost.add(trade.value()).add(trade.fee());
                continue;
            }
            final BigDecimal sold = trade.qty().negate();
            final BigDecimal soldCost = qty.signum() == 0
                                        ? BigDecimal.ZERO
                                        : cost.multiply(sold).divide(qty, MathContext.DECIMAL64);
            realized = realized.add(trade.value()).subtract(trade.fee()).subtract(soldCost);
            cost = cost.subtract(soldCost);
            qty = qty.subtract(sold);
        }
        return new Position(qty, cost.setScale(Money.SCALE, RoundingMode.HALF_EVEN),
                realized.setScale(Money.SCALE, RoundingMode.HALF_EVEN));
    }
}
