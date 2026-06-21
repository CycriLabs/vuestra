package com.cycrilabs.vuestra.api.composition.api.business.command.projects.entity;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.business.identifiers.api.definitions.entity.CreateBusinessIdentifierDefinitionDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.CreateProjectDTO;

@Getter
@Setter
public class CreateProjectPayloadDTO {
    @NotNull
    @Valid
    private CreateProjectDTO project;
    @NotNull
    @Valid
    private CreateBusinessIdentifierDefinitionDTO identifierDefinition;
}
