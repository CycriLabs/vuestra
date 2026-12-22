package com.cycrilabs.vuestra.accounting.api.shared.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DataPointDTO {
    private LocalDate date;
    private BigDecimal value;
}
