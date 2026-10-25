package com.cycrilabs.vuestra.accounting.api.reports.entity;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Dividend amount in the currency of the report: after taxes and fees ({@code net}) and before
 * ({@code gross}).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DividendAmountDTO {
    private BigDecimal net;
    private BigDecimal gross;

    public static DividendAmountDTO zero() {
        return new DividendAmountDTO(BigDecimal.ZERO, BigDecimal.ZERO);
    }

    public DividendAmountDTO plus(final DividendAmountDTO other) {
        return new DividendAmountDTO(net.add(other.net), gross.add(other.gross));
    }
}
