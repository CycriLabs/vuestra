package com.cycrilabs.vuestra.projects.api.projects.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.validator.constraints.Length;

import com.cycrilabs.vuestra.acl.ext.dto.GrantDTO;
import com.cycrilabs.vuestra.acl.ext.entity.PrincipalType;
import com.cycrilabs.vuestra.acl.ext.entity.Visibility;

@Getter
@Setter
public class CreateProjectDTO {
    public static final int MAX_ID_LENGTH = 512;

    @Length(max = MAX_ID_LENGTH)
    private String issuePatternId;
    @NotBlank
    private String title;
    private String description;
    @NotNull
    private ProjectState state;
    @NotNull
    private ProjectType type;
    private String manager;
    private LocalDateTime startDate;
    private LocalDateTime dueDate;
    private UUID workflowId;
    @NotNull
    private String creator;
    /**
     * Whether the project is planned in sprints (Scrum).
     */
    private boolean scrumEnabled;
    /**
     * The organization that should own the project, one the current person is actively employed
     * by; missing for the current person.
     */
    private UUID organizationId;
    /**
     * Visibility of the project; {@link Visibility#PRIVATE} if missing.
     */
    private Visibility visibility;
    /**
     * Owner of the project, set by the orchestrator from {@link #organizationId}; values sent by
     * clients are replaced.
     */
    private PrincipalType ownerType;
    private UUID ownerId;
    /**
     * The initial ACL entries, set by the orchestrator; values sent by clients are replaced.
     */
    private List<GrantDTO> entries = new ArrayList<>();
}
