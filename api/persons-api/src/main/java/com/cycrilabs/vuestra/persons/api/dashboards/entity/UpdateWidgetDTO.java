package com.cycrilabs.vuestra.persons.api.dashboards.entity;

import java.io.Serializable;
import java.util.Map;
import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateWidgetDTO {
    private UUID id;
    @NotBlank
    private String type;
    @NotNull
    @Min(0)
    @Max(11)
    private Integer x;
    @NotNull
    @Min(0)
    private Integer y;
    @NotNull
    @Min(1)
    @Max(12)
    private Integer w;
    @NotNull
    @Min(1)
    private Integer h;
    private Map<String, Serializable> config;
}

