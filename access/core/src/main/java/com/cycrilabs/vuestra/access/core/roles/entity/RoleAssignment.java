package com.cycrilabs.vuestra.access.core.roles.entity;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Assigns a role to a person. The person lives in the persons schema, so there is no foreign
 * key.
 */
@Getter
@Setter
@Entity
public class RoleAssignment extends BaseEntity {
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Role role;
    @NotNull
    private UUID personId;
}
