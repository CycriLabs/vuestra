package com.cycrilabs.vuestra.projects.api.workflows.entity;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jax.rs.ext.base.BaseDTO;

/**
 * DTO representing a workflow transition between states.
 */
@Getter
@Setter
public class WorkflowTransitionDTO extends BaseDTO {
    private String name;
    private String fromStateId;
    private String toStateId;
    private String description;
    private String color;
}
