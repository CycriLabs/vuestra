package com.cycrilabs.vuestra.accounting.api.tags.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

@Getter
@Setter
@NoArgsConstructor
public class TagDTO extends BaseDTO {
    private UUID id;
    private String name;
    private String color;
}
