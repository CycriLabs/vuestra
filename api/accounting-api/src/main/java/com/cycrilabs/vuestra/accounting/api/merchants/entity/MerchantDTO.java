package com.cycrilabs.vuestra.accounting.api.merchants.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.jax.rs.ext.base.BaseDTO;

@Getter
@Setter
@NoArgsConstructor
public class MerchantDTO extends BaseDTO {
    private UUID id;
    private String name;
    private String color;
    private String iconUrl;
}
