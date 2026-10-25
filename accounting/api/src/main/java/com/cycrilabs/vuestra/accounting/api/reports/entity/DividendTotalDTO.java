package com.cycrilabs.vuestra.accounting.api.reports.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Totals of the months of a dividend report; months without the amount are ignored, and an
 * amount is {@code null} if no month has it.
 */
@Getter
@Setter
@NoArgsConstructor
public class DividendTotalDTO {
    private DividendAmountDTO received;
    private DividendAmountDTO forecast;
    /**
     * {@code received + forecast}.
     */
    private DividendAmountDTO sum;
}
