-- Icons of securities, e.g. company logos, read from an icon provider and served by the backend, so
-- clients never call the provider; a looked-up security without icon is stored without content, so
-- the provider is not asked again before the icon is refreshed.

-- com.cycrilabs.vuestra.accounting.core.securityicons.entity.SecurityIcon
CREATE TABLE security_icons
(
    -- BaseEntity
    id           UUID                        NOT NULL,
    creator      VARCHAR(255),
    created      TIMESTAMP(6),
    updated      TIMESTAMP(6),
    -- SecurityIcon
    security_id  UUID                        NOT NULL,
    provider     VARCHAR(255)                NOT NULL,
    media_type   VARCHAR(255),
    content      BYTEA,
    retrieved_at TIMESTAMP(6) WITH TIME ZONE NOT NULL,

    CONSTRAINT pk_security_icons PRIMARY KEY (id),
    CONSTRAINT uk_security_icons_security UNIQUE (security_id),
    CONSTRAINT fk_security_icons_security FOREIGN KEY (security_id) REFERENCES securities (id)
);
