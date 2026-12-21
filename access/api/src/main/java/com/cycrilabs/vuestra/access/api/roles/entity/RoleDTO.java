package com.cycrilabs.vuestra.access.api.roles.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * A named set of permissions that applies to the persons it is assigned to, or to every person.
 */
@Getter
@Setter
@NoArgsConstructor
public class RoleDTO {
    private UUID id;
    /**
     * Unique technical name derived from the name, e.g. {@code member}.
     */
    private String code;
    private String name;
    private String description;
    /**
     * System roles are created by vuestra; they cannot be renamed or deleted.
     */
    private boolean system;
    /**
     * The role applies to every person without an assignment.
     */
    private boolean defaultForAll;
    /**
     * The role grants every permission, also ones added later; {@link #permissions} is empty.
     */
    private boolean allPermissions;
    /**
     * Permission keys, sorted.
     */
    private List<String> permissions = new ArrayList<>();
    /**
     * Number of persons the role is assigned to.
     */
    private long assignmentCount;
    private String creator;
    private LocalDateTime created;
    private LocalDateTime updated;
}
