package com.cycrilabs.vuestra.projects.api.workflows.entity;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateWorkflowDTO {
    private String name;
    private String description;
    /**
     * Whether the workflow is a standard workflow; {@code null} keeps the setting.
     */
    private Boolean standard;
    private List<CreateWorkflowStateDTO> states;
    private List<CreateWorkflowTransitionDTO> transitions;
}
