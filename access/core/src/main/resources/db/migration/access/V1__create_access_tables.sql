-- Tables for the access domain (com.cycrilabs.vuestra.access.core).
-- The schema is created and set as default by Flyway (quarkus.flyway.access.schemas=access).

-- com.cycrilabs.vuestra.access.core.roles.entity.Role
CREATE TABLE role
(
    -- BaseEntity
    id              UUID         NOT NULL,
    creator         VARCHAR(255),
    created         TIMESTAMP(6),
    updated         TIMESTAMP(6),
    -- Role
    code            VARCHAR(255) NOT NULL,
    name            VARCHAR(255) NOT NULL,
    description     VARCHAR(1024),
    system          BOOLEAN      NOT NULL DEFAULT FALSE,
    default_for_all BOOLEAN      NOT NULL DEFAULT FALSE,
    all_permissions BOOLEAN      NOT NULL DEFAULT FALSE,

    CONSTRAINT pk_role PRIMARY KEY (id),
    CONSTRAINT uk_role_code UNIQUE (code)
);

-- Role.permissions
CREATE TABLE role_permission
(
    role_id    UUID         NOT NULL,
    permission VARCHAR(255) NOT NULL,

    CONSTRAINT pk_role_permission PRIMARY KEY (role_id, permission),
    CONSTRAINT fk_role_permission_role FOREIGN KEY (role_id) REFERENCES role (id) ON DELETE CASCADE
);

-- com.cycrilabs.vuestra.access.core.roles.entity.RoleAssignment
-- person_id references persons.person without a foreign key, as it lives in another schema.
CREATE TABLE role_assignment
(
    -- BaseEntity
    id        UUID NOT NULL,
    creator   VARCHAR(255),
    created   TIMESTAMP(6),
    updated   TIMESTAMP(6),
    -- RoleAssignment
    role_id   UUID NOT NULL,
    person_id UUID NOT NULL,

    CONSTRAINT pk_role_assignment PRIMARY KEY (id),
    CONSTRAINT uk_role_assignment UNIQUE (role_id, person_id),
    CONSTRAINT fk_role_assignment_role FOREIGN KEY (role_id) REFERENCES role (id) ON DELETE CASCADE
);

CREATE INDEX idx_role_assignment_person ON role_assignment (person_id);

-- System roles: every person is a member; administrators hold every permission of the catalog.
INSERT INTO role (id, creator, created, updated, code, name, description, system, default_for_all,
                  all_permissions)
VALUES ('6f3d2a4e-0c1b-4b7e-9a51-2f6c8d0e1a01', 'system', now(), now(), 'member', 'Member',
        'Applies to every person', TRUE, TRUE, FALSE),
       ('6f3d2a4e-0c1b-4b7e-9a51-2f6c8d0e1a02', 'system', now(), now(), 'administrator',
        'Administrator', 'Holds every permission', TRUE, FALSE, TRUE);

-- What every signed-in user was allowed to do before roles moved into vuestra.
INSERT INTO role_permission (role_id, permission)
VALUES ('6f3d2a4e-0c1b-4b7e-9a51-2f6c8d0e1a01', 'projects.create'),
       ('6f3d2a4e-0c1b-4b7e-9a51-2f6c8d0e1a01', 'issues.create'),
       ('6f3d2a4e-0c1b-4b7e-9a51-2f6c8d0e1a01', 'posts.create'),
       ('6f3d2a4e-0c1b-4b7e-9a51-2f6c8d0e1a01', 'accounting.accounts.create'),
       ('6f3d2a4e-0c1b-4b7e-9a51-2f6c8d0e1a01', 'ai-nexus.chat.create'),
       ('6f3d2a4e-0c1b-4b7e-9a51-2f6c8d0e1a01', 'ai-nexus.receipts.parse');
