package com.cycrilabs.vuestra.accounting.api.tags.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.validation.constraints.HexCode;

@Getter
@Setter
@NoArgsConstructor
public class UpdateTagDTO {
    private String name;
    @HexCode
    private String color;
}
