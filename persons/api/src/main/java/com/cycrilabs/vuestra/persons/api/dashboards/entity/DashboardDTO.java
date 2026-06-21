package com.cycrilabs.vuestra.persons.api.dashboards.entity;

import java.util.List;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

@Getter
@Setter
public class DashboardDTO extends BaseDTO {
    private UUID id;
    private String name;
    private String description;
    private List<WidgetDTO> widgets;
}

