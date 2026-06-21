package com.cycrilabs.vuestra.accounting.core.merchants.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

@Getter
@Setter
@Entity
@Table(name = "merchants")
@NamedQuery(name = Merchant.FIND_ALL, query = "SELECT m FROM Merchant m")
@NamedQuery(name = Merchant.COUNT_ALL, query = "SELECT COUNT(m) FROM Merchant m")
public class Merchant extends BaseEntity {
    public static final String FIND_ALL = "Merchant.findAll";
    public static final String COUNT_ALL = "Merchant.countAll";

    @NotNull
    private String name;
    @NotNull
    private String color;
    private String iconUrl;
}
