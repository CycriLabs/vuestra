package com.cycrilabs.vuestra.accounting.api.investments.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SecurityPriceDTO {
    private UUID securityId;
    private LocalDate date;
    private BigDecimal price;
    private String currency;
}
