-- Envers audit tables for the access of accounts. 'revend' is written by the
-- ValidityAuditStrategy; the columns of BaseEntity are not audited.

-- com.cycrilabs.vuestra.accounting.core.accounts.entity.Account, only #ownership and #visibility
CREATE TABLE accounts_aud
(
    id         UUID    NOT NULL,
    rev        INTEGER NOT NULL,
    revtype    SMALLINT,
    revend     INTEGER,
    owner_type VARCHAR(32),
    owner_id   UUID,
    visibility VARCHAR(32),

    CONSTRAINT pk_accounts_aud PRIMARY KEY (rev, id),
    CONSTRAINT fk_accounts_aud_revision FOREIGN KEY (rev) REFERENCES revision_info (id),
    CONSTRAINT fk_accounts_aud_revend FOREIGN KEY (revend) REFERENCES revision_info (id)
);
CREATE INDEX idx_accounts_aud_revend
    ON accounts_aud (revend);

-- com.cycrilabs.vuestra.accounting.core.accounts.entity.AccountAclEntry
CREATE TABLE account_acl_aud
(
    id             UUID    NOT NULL,
    rev            INTEGER NOT NULL,
    revtype        SMALLINT,
    revend         INTEGER,
    principal_type VARCHAR(32),
    principal_id   UUID,
    permission     VARCHAR(32),
    account_id     UUID,

    CONSTRAINT pk_account_acl_aud PRIMARY KEY (rev, id),
    CONSTRAINT fk_account_acl_aud_revision FOREIGN KEY (rev) REFERENCES revision_info (id),
    CONSTRAINT fk_account_acl_aud_revend FOREIGN KEY (revend) REFERENCES revision_info (id)
);
CREATE INDEX idx_account_acl_aud_revend
    ON account_acl_aud (revend);
CREATE INDEX idx_account_acl_aud_account_id
    ON account_acl_aud (account_id);

-- The ValidityAuditStrategy ends the previous revision of a changed row and fails if there is
-- none, so existing accounts and entries start with one.
INSERT INTO revision_info (id, timestamp)
SELECT nextval('revision_info_seq'), CAST(EXTRACT(EPOCH FROM now()) * 1000 AS BIGINT)
WHERE EXISTS (SELECT 1 FROM accounts);
INSERT INTO accounts_aud (id, rev, revtype, owner_type, owner_id, visibility)
SELECT id, currval('revision_info_seq'), 0, owner_type, owner_id, visibility
FROM accounts;
INSERT INTO account_acl_aud (id, rev, revtype, principal_type, principal_id, permission,
                             account_id)
SELECT id, currval('revision_info_seq'), 0, principal_type, principal_id, permission, account_id
FROM account_acl;
