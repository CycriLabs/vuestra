package com.cycrilabs.vuestra.accounting.api.shared.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DataPointDTO {
    private LocalDateTime date;
    private BigDecimal value;
}
