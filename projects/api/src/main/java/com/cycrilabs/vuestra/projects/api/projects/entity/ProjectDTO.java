package com.cycrilabs.vuestra.projects.api.projects.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.PrincipalType;
import com.cycrilabs.vuestra.acl.ext.entity.Visibility;
import com.cycrilabs.vuestra.service.api.common.BaseDTO;

@Getter
@Setter
public class ProjectDTO extends BaseDTO {
    /**
     * Internal unique identifier of the project.
     */
    private UUID id;
    private String issuePatternId;
    private String title;
    private String slug;
    private String description;
    private ProjectState state;
    private ProjectType type;
    private String manager;
    private LocalDateTime startDate;
    private LocalDateTime dueDate;
    private UUID workflowId;
    /**
     * Whether the project is planned in sprints (Scrum).
     */
    private boolean scrumEnabled;
    /**
     * Owner of the project; missing for projects created before ownership existed.
     */
    private PrincipalType ownerType;
    private UUID ownerId;
    private Visibility visibility;
    /**
     * The effective permission of the current user on the project; missing where the project is
     * part of another entity, e.g. an issue.
     */
    private Permission myPermission;
}
