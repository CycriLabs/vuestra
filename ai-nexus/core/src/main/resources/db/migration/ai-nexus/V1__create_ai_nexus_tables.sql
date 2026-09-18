-- Tables for the ai-nexus domain (com.cycrilabs.vuestra.nexus.core.infrastructure).
-- The schema is created and set as default by Flyway (quarkus.flyway.ai-nexus.schemas=ai_nexus).

-- com.cycrilabs.vuestra.nexus.core.infrastructure.audit.entity.Audit
CREATE TABLE audits
(
    -- BaseEntity
    id                 UUID         NOT NULL,
    creator            VARCHAR(255),
    created            TIMESTAMP(6),
    updated            TIMESTAMP(6),
    -- Audit
    interface_name     VARCHAR(255) NOT NULL,
    method_name        VARCHAR(255) NOT NULL,
    input_token_count  INTEGER      NOT NULL,
    output_token_count INTEGER      NOT NULL,
    total_token_count  INTEGER      NOT NULL,
    finish_reason      VARCHAR(255),

    CONSTRAINT pk_audits PRIMARY KEY (id)
);

-- com.cycrilabs.vuestra.nexus.core.infrastructure.cache.entity.CacheItem
-- 'data' is mapped as @Lob byte[], which Hibernate maps to a PostgreSQL large object (oid).
CREATE TABLE caches
(
    -- BaseEntity
    id       UUID         NOT NULL,
    creator  VARCHAR(255),
    created  TIMESTAMP(6),
    updated  TIMESTAMP(6),
    -- CacheItem
    checksum VARCHAR(255),
    data     OID,

    CONSTRAINT pk_caches PRIMARY KEY (id),
    -- Named 'pid_index' by the @Index declaration on CacheItem.
    CONSTRAINT pid_index UNIQUE (checksum)
);
