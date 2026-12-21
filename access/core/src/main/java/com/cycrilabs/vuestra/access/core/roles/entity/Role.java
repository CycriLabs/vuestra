package com.cycrilabs.vuestra.access.core.roles.entity;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * A named set of permissions. Roles apply to the persons they are assigned to, or to every
 * person if {@link #defaultForAll} is set.
 */
@Getter
@Setter
@Entity
@Table(name = "role")
@NamedQuery(name = Role.FIND_EFFECTIVE,
        query = "SELECT DISTINCT r FROM Role r LEFT JOIN FETCH r.permissions"
                + " WHERE r.defaultForAll = true OR EXISTS (SELECT a FROM RoleAssignment a"
                + " WHERE a.role = r AND a.personId = :" + Role.PARAM_PERSON_ID + ")")
public class Role extends BaseEntity {
    public static final String FIND_EFFECTIVE = "Role.findEffective";
    public static final String PARAM_PERSON_ID = "personId";

    /**
     * Code of the system role every person holds.
     */
    public static final String MEMBER = "member";
    /**
     * Code of the system role that holds every permission.
     */
    public static final String ADMINISTRATOR = "administrator";

    /**
     * Unique technical name, e.g. {@value #MEMBER}.
     */
    @NotBlank
    private String code;
    @NotBlank
    private String name;
    private String description;
    /**
     * System roles are created by migrations and cannot be deleted.
     */
    private boolean system;
    /**
     * The role applies to every person, without an assignment.
     */
    private boolean defaultForAll;
    /**
     * The role grants every permission of the catalog instead of {@link #permissions}.
     */
    private boolean allPermissions;
    @ElementCollection
    @CollectionTable(name = "role_permission", joinColumns = @JoinColumn(name = "role_id"))
    @Column(name = "permission")
    private Set<String> permissions = new HashSet<>();
}
