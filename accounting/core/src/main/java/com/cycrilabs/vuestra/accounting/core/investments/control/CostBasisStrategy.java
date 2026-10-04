package com.cycrilabs.vuestra.accounting.core.investments.control;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Calculates the cost basis of a position. The weighted average method is the default; lot-based
 * methods (e.g. FIFO for tax reports) can be added as further strategies.
 */
public interface CostBasisStrategy {
    /**
     * A trade of a security, all amounts in the currency of the account.
     *
     * @param qty bought (positive) or sold (negative) quantity
     * @param value the absolute traded value ({@code |qty| * price})
     * @param fee the fees of the trade
     */
    record CostTrade(LocalDate date, BigDecimal qty, BigDecimal value, BigDecimal fee) {
    }

    /**
     * The position after all trades.
     *
     * @param qty the remaining quantity
     * @param costBasis the cost of the remaining quantity including fees
     * @param realizedGain the gain of all sells (proceeds minus fees minus their cost)
     */
    record Position(BigDecimal qty, BigDecimal costBasis, BigDecimal realizedGain) {
    }

    /**
     * @param trades the trades of one security in chronological order
     */
    Position calculate(List<CostTrade> trades);
}
