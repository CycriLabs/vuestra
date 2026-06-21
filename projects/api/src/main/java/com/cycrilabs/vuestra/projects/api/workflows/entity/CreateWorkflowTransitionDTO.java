package com.cycrilabs.vuestra.projects.api.workflows.entity;

import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateWorkflowTransitionDTO {
    @NotBlank
    private String name;
    @NotBlank
    private String fromStateName;
    @NotBlank
    private String toStateName;
    private String description;
    private String color;
}
