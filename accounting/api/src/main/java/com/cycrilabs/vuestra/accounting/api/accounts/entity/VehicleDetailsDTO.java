package com.cycrilabs.vuestra.accounting.api.accounts.entity;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Details of an account of type {@link AccountType#VEHICLE}.
 */
@Getter
@Setter
@NoArgsConstructor
public class VehicleDetailsDTO {
    private String make;
    private String model;
    @Positive
    private Integer year;
    @PositiveOrZero
    private Integer mileageValue;
    private MileageUnit mileageUnit;
}
