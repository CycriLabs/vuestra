package com.cycrilabs.vuestra.orchestrator.api.business.command.projects.entity;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.projects.api.workflows.entity.CreateWorkflowDTO;

@Getter
@Setter
public class CreateWorkflowPayloadDTO {
    @NotNull
    @Valid
    private CreateWorkflowDTO workflow;
    /**
     * Optional project slug. If provided, the process will attach the created workflow to the
     * project identified by this slug.
     */
    private String projectSlug;
}
