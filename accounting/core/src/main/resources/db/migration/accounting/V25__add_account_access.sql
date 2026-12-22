-- Owner, visibility and access control list of accounts (com.cycrilabs.vuestra.acl.ext).

-- com.cycrilabs.vuestra.accounting.core.accounts.entity.Account#ownership and #visibility
ALTER TABLE accounts
    ADD COLUMN owner_type VARCHAR(32),
    ADD COLUMN owner_id   UUID,
    ADD COLUMN visibility VARCHAR(32) NOT NULL DEFAULT 'PRIVATE';

-- Existing accounts stay visible to all authenticated users. Their creator becomes the owner if
-- it is a person id; accounts without such a creator have no owner and are read-only for all.
UPDATE accounts
SET visibility = 'AUTHENTICATED';
UPDATE accounts
SET owner_type = 'PERSON',
    owner_id   = CAST(creator AS UUID)
WHERE creator ~* '^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$';

ALTER TABLE accounts
    ALTER COLUMN visibility DROP DEFAULT,
    ADD CONSTRAINT ck_accounts_owner CHECK ((owner_type IS NULL) = (owner_id IS NULL));

CREATE INDEX idx_accounts_owner
    ON accounts (owner_type, owner_id);

-- com.cycrilabs.vuestra.accounting.core.accounts.entity.AccountAclEntry
CREATE TABLE account_acl
(
    -- BaseEntity
    id             UUID         NOT NULL,
    creator        VARCHAR(255),
    created        TIMESTAMP(6),
    updated        TIMESTAMP(6),
    -- AclEntryBase
    principal_type VARCHAR(32)  NOT NULL,
    principal_id   UUID         NOT NULL,
    permission     VARCHAR(32)  NOT NULL,
    -- AccountAclEntry
    account_id     UUID         NOT NULL,

    CONSTRAINT pk_account_acl PRIMARY KEY (id),
    CONSTRAINT uk_account_acl_principal UNIQUE (account_id, principal_type, principal_id),
    CONSTRAINT fk_account_acl_account FOREIGN KEY (account_id) REFERENCES accounts (id)
);

CREATE INDEX idx_account_acl_principal
    ON account_acl (principal_type, principal_id);
