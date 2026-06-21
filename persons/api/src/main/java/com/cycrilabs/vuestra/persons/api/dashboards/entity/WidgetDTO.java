package com.cycrilabs.vuestra.persons.api.dashboards.entity;

import java.util.Map;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

@Getter
@Setter
public class WidgetDTO extends BaseDTO {
    private UUID id;
    private String type;
    private Integer x;
    private Integer y;
    private Integer w;
    private Integer h;
    private Map<String, Object> config;
}


