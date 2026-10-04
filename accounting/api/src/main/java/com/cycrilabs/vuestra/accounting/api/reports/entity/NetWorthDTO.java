package com.cycrilabs.vuestra.accounting.api.reports.entity;

import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class NetWorthDTO {
    private String currency;
    private ReportInterval interval;
    private List<NetWorthPointDTO> points;
}
