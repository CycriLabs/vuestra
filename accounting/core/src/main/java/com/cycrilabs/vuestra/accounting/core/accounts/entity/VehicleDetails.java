package com.cycrilabs.vuestra.accounting.core.accounts.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.MileageUnit;

@Getter
@Setter
@Entity
@Table(name = "vehicle_details")
public class VehicleDetails extends AccountDetails {
    private String make;
    private String model;
    private Integer year;
    private Integer mileageValue;
    @Enumerated(EnumType.STRING)
    private MileageUnit mileageUnit;
}
