package com.cycrilabs.vuestra.orchestrator.api.business.command.projects.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DeleteIssueRelationshipDTO {
    private UUID relationshipId;
}
