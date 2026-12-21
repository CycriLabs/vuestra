package com.cycrilabs.vuestra.orchestrator.api.business.command.access.entity;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AssignRoleDTO {
    @NotNull
    private UUID personId;
}
