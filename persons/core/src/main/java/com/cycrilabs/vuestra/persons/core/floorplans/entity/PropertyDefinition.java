package com.cycrilabs.vuestra.persons.core.floorplans.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.PropertyEntityType;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionEntity;

/**
 * Definition of a user-defined property of entities of an organization, e.g. of its desks. Keys
 * are unique per organization and entity type.
 */
@Getter
@Setter
@Entity
@Table(uniqueConstraints = {
        @UniqueConstraint(name = "uk_property_definition_key",
                columnNames = { PropertyDefinition.COLUMN_ORGANIZATION_ID,
                        PropertyDefinition.COLUMN_ENTITY_TYPE,
                        PropertyDefinitionEntity.COLUMN_KEY })
})
public class PropertyDefinition extends PropertyDefinitionEntity {
    public static final String COLUMN_ORGANIZATION_ID = "organization_id";
    public static final String COLUMN_ENTITY_TYPE = "entity_type";

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_ORGANIZATION_ID,
            foreignKey = @ForeignKey(name = "fk_property_definition_organization"))
    private Person organization;
    @NotNull
    @Enumerated(EnumType.STRING)
    private PropertyEntityType entityType;
}
