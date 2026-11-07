package com.cycrilabs.vuestra.persons.core.organizations.entity;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person;

/**
 * A team of employees of an organization. Members are employments, so removing an employee
 * removes their memberships; an employee can be in several teams. Names are unique per
 * organization, ignoring case.
 */
@Getter
@Setter
@Entity
public class Team extends BaseEntity {
    public static final String COLUMN_ORGANIZATION_ID = "organization_id";
    public static final int MAX_NAME_LENGTH = 100;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_ORGANIZATION_ID,
            foreignKey = @ForeignKey(name = "fk_team_organization"))
    private Person organization;
    @NotBlank
    @Size(max = MAX_NAME_LENGTH)
    private String name;
    @Size(max = 255)
    private String description;
    @ManyToMany
    @JoinTable(name = "team_member",
            joinColumns = @JoinColumn(name = "team_id",
                    foreignKey = @ForeignKey(name = "fk_team_member_team")),
            inverseJoinColumns = @JoinColumn(name = "employment_id",
                    foreignKey = @ForeignKey(name = "fk_team_member_employment")))
    private Set<Employment> members = new HashSet<>();
}
