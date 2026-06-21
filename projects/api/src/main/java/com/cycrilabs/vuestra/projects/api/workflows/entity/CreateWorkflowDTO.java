package com.cycrilabs.vuestra.projects.api.workflows.entity;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateWorkflowDTO {
    @NotBlank
    private String name;
    private String description;
    private boolean standard;
    @NotNull
    private List<CreateWorkflowStateDTO> states;
    @NotNull
    private List<CreateWorkflowTransitionDTO> transitions;
    @NotNull
    private String creator;
}
