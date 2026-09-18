-- Tables for the business-identifiers domain
-- (com.cycrilabs.vuestra.business.identifiers.core).
-- The schema is created and set as default by Flyway
-- (quarkus.flyway.business-identifiers.schemas=business_identifiers).

-- com.cycrilabs.vuestra.business.identifiers.core.definitions.entity.BusinessIdentifierDefinition
CREATE TABLE business_identifier_definition
(
    -- BaseEntity
    id         UUID         NOT NULL,
    creator    VARCHAR(255),
    created    TIMESTAMP(6),
    updated    TIMESTAMP(6),
    -- BusinessIdentifierDefinition
    pattern_id VARCHAR(512) NOT NULL,
    pattern    VARCHAR(512) NOT NULL,
    start      FLOAT(53)    NOT NULL,
    step       FLOAT(53)    NOT NULL,
    format     VARCHAR(255),
    deleted    BOOLEAN      NOT NULL DEFAULT FALSE,

    CONSTRAINT pk_business_identifier_definition PRIMARY KEY (id),
    -- Named 'pid_index' by the @Index declaration on BusinessIdentifierDefinition.
    CONSTRAINT pid_index UNIQUE (pattern_id)
);

-- com.cycrilabs.vuestra.business.identifiers.core.identifiers.entity.BusinessIdentifier
-- Shares its primary key with the definition it counts for (@MapsId).
CREATE TABLE business_identifier
(
    -- BaseEntity (the id is derived from the definition)
    business_identifier_definition_id UUID      NOT NULL,
    creator                           VARCHAR(255),
    created                           TIMESTAMP(6),
    updated                           TIMESTAMP(6),
    -- BusinessIdentifier
    last                              FLOAT(53) NOT NULL,

    CONSTRAINT pk_business_identifier PRIMARY KEY (business_identifier_definition_id)
);

ALTER TABLE business_identifier
    ADD CONSTRAINT fk_business_identifier_definition
        FOREIGN KEY (business_identifier_definition_id)
            REFERENCES business_identifier_definition (id);
