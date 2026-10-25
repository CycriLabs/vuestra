package com.cycrilabs.vuestra.accounting.api.reports.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Range of years, both included.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class YearRangeDTO {
    private int from;
    private int to;
}
