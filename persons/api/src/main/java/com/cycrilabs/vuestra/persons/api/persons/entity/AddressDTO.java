package com.cycrilabs.vuestra.persons.api.persons.entity;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

@Getter
@Setter
public class AddressDTO extends BaseDTO {
    private String country;
    private String region;
    private String zipCode;
    private String city;
    private String street;
    private String houseNumber;
}
