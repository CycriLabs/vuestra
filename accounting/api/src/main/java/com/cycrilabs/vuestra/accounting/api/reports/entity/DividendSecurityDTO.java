package com.cycrilabs.vuestra.accounting.api.reports.entity;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Security of a dividend report.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DividendSecurityDTO {
    private UUID securityId;
    private String ticker;
    private String name;
}
