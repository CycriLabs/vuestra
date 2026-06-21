package com.cycrilabs.vuestra.accounting.api.merchants.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.validation.constraints.HexCode;

@Getter
@Setter
@NoArgsConstructor
public class UpdateMerchantDTO {
    private String name;
    @HexCode
    private String color;
    private String iconUrl;
}
