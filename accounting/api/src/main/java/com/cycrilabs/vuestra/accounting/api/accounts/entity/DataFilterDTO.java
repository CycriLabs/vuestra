package com.cycrilabs.vuestra.accounting.api.accounts.entity;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class DataFilterDTO {
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Integer desiredDataPoints;
}
