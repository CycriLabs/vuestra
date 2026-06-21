package com.cycrilabs.vuestra.persons.api.dashboards.entity;

import java.util.List;

import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateDashboardDTO {
    @NotBlank
    private String name;
    private String description;
    @NotBlank
    private String creator;
    private List<CreateWidgetDTO> widgets;
}

