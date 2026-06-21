package com.cycrilabs.vuestra.persons.core.persons.entity;

import jakarta.persistence.Entity;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

@Getter
@Setter
@Entity
public class Address extends BaseEntity {
    private String country;
    private String region;
    private String zipCode;
    private String city;
    private String street;
    private String houseNumber;
}
