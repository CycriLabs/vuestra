package com.cycrilabs.vuestra.orchestrator.api.business.query.access.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * A person a role is assigned to.
 */
@Getter
@Setter
@NoArgsConstructor
public class RoleMemberDTO {
    private UUID personId;
    /**
     * Name and email of the person; empty if the person no longer exists.
     */
    private String firstName;
    private String lastName;
    private String email;
    /**
     * Email of the person who assigned the role.
     */
    private String assignedBy;
    private LocalDateTime assigned;
}
