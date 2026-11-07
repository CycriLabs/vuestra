-- User-defined properties of desks (com.cycrilabs.vuestra.persons.core.floorplans).

-- com.cycrilabs.vuestra.persons.core.floorplans.entity.PropertyDefinition
-- (com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionEntity)
-- 'settings' holds the type-specific settings and the default value.
CREATE TABLE property_definition
(
    -- BaseEntity
    id              UUID         NOT NULL,
    creator         VARCHAR(255),
    created         TIMESTAMP(6),
    updated         TIMESTAMP(6),
    -- PropertyDefinitionEntity
    property_key    VARCHAR(100) NOT NULL,
    name            VARCHAR(100) NOT NULL,
    description     VARCHAR(255),
    type            VARCHAR(50)  NOT NULL,
    required        BOOLEAN      NOT NULL DEFAULT FALSE,
    placeholder     VARCHAR(255),
    position        INTEGER      NOT NULL DEFAULT 0,
    settings        JSONB        NOT NULL DEFAULT '{}',
    -- PropertyDefinition
    organization_id UUID         NOT NULL,
    entity_type     VARCHAR(50)  NOT NULL,

    CONSTRAINT pk_property_definition PRIMARY KEY (id),
    CONSTRAINT uk_property_definition_key UNIQUE (organization_id, entity_type, property_key),
    CONSTRAINT fk_property_definition_organization FOREIGN KEY (organization_id)
        REFERENCES person (id)
);

-- com.cycrilabs.vuestra.persons.core.floorplans.entity.Desk
-- Values of the desk properties by key, synced from 'data.desk.properties' of the marker.
ALTER TABLE desk
    ADD COLUMN properties JSONB NOT NULL DEFAULT '{}';
