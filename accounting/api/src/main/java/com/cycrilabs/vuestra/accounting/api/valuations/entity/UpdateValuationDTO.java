package com.cycrilabs.vuestra.accounting.api.valuations.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateValuationDTO {
    private LocalDate date;
    private BigDecimal amount;
    private String name;
    private String notes;
}
