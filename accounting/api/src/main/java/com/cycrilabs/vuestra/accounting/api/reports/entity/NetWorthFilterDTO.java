package com.cycrilabs.vuestra.accounting.api.reports.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class NetWorthFilterDTO extends ReportFilterDTO {
    /**
     * Distance between the data points; {@link ReportInterval#MONTH} if not provided.
     */
    private ReportInterval interval;
}
