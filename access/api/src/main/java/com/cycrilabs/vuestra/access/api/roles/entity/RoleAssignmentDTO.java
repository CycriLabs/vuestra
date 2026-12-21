package com.cycrilabs.vuestra.access.api.roles.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Assignment of a role to a person.
 */
@Getter
@Setter
@NoArgsConstructor
public class RoleAssignmentDTO {
    private UUID personId;
    /**
     * Email of the person who assigned the role.
     */
    private String creator;
    private LocalDateTime created;
}
