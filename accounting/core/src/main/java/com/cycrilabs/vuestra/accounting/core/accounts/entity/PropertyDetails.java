package com.cycrilabs.vuestra.accounting.core.accounts.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.AreaUnit;

@Getter
@Setter
@Entity
@Table(name = "property_details")
public class PropertyDetails extends AccountDetails {
    private Integer yearBuilt;
    @Column(precision = 19, scale = 4)
    private BigDecimal areaValue;
    @Enumerated(EnumType.STRING)
    private AreaUnit areaUnit;
}
