-- Ledger entries: every change of an account balance is an entry. The common columns move from
-- 'transactions' to 'entries'; transactions and valuations are joined subtypes that share the
-- primary key with their entry (InheritanceType.JOINED). Entries, transactions, valuations and
-- transaction items are audited with Hibernate Envers.

-- com.cycrilabs.vuestra.accounting.core.entries.entity.Entry
CREATE TABLE entries
(
    -- BaseEntity
    id          UUID           NOT NULL,
    creator     VARCHAR(255),
    created     TIMESTAMP(6),
    updated     TIMESTAMP(6),
    -- Entry
    account_id  UUID           NOT NULL,
    date        DATE           NOT NULL,
    time        TIME(6),
    amount      NUMERIC(19, 4) NOT NULL,
    currency    VARCHAR(3)     NOT NULL,
    name        VARCHAR(255)   NOT NULL,
    notes       VARCHAR(32600),
    excluded    BOOLEAN        NOT NULL DEFAULT FALSE,
    status      VARCHAR(255)   NOT NULL,
    external_id VARCHAR(255),
    import_id   UUID,

    CONSTRAINT pk_entries PRIMARY KEY (id),
    CONSTRAINT fk_entries_account FOREIGN KEY (account_id) REFERENCES accounts (id)
);

-- Transactions without an account cannot become entries and abort the migration.
DO
$$
    BEGIN
        IF EXISTS (SELECT 1 FROM transactions WHERE account_id IS NULL) THEN
            RAISE EXCEPTION 'transactions without account_id cannot be migrated to entries: %',
                (SELECT STRING_AGG(id::TEXT, ', ') FROM transactions WHERE account_id IS NULL);
        END IF;
    END
$$;

-- Existing transactions keep their ID, so references from transaction items, balance entries and
-- taggables stay valid. The issue timestamp is split into date and time.
INSERT INTO entries (id, creator, created, updated, account_id, date, time, amount, currency, name,
                     status)
SELECT t.id,
       t.creator,
       t.created,
       t.updated,
       t.account_id,
       t.issue_date::DATE,
       t.issue_date::TIME,
       t.amount,
       a.currency,
       t.description,
       t.status
FROM transactions t
         JOIN accounts a ON a.id = t.account_id;

-- com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction
DROP INDEX idx_issue_data;
DROP INDEX idx_transactions_account_id;
ALTER TABLE transactions
    DROP CONSTRAINT fk_account,
    DROP COLUMN amount,
    DROP COLUMN issue_date,
    DROP COLUMN description,
    DROP COLUMN account_id,
    DROP COLUMN status,
    ADD CONSTRAINT fk_transactions_entry FOREIGN KEY (id) REFERENCES entries (id);

-- com.cycrilabs.vuestra.accounting.core.valuations.entity.Valuation
CREATE TABLE valuations
(
    id   UUID         NOT NULL,
    kind VARCHAR(255) NOT NULL,

    CONSTRAINT pk_valuations PRIMARY KEY (id),
    CONSTRAINT fk_valuations_entry FOREIGN KEY (id) REFERENCES entries (id)
);

-- Initial balances (balance entries without transaction) become opening anchors. The anchor is
-- dated before the first transaction of the account, so that it precedes all cash flows.
INSERT INTO entries (id, creator, created, updated, account_id, date, amount, currency, name,
                     status)
SELECT b.id,
       b.creator,
       b.created,
       b.updated,
       b.account_id,
       LEAST(COALESCE(b.created::DATE, CURRENT_DATE),
             (SELECT MIN(e.date) - 1 FROM entries e WHERE e.account_id = b.account_id)),
       b.balance,
       a.currency,
       'Opening balance',
       'FINAL'
FROM account_balance_entries b
         JOIN accounts a ON a.id = b.account_id
WHERE b.transaction_id IS NULL;

INSERT INTO valuations (id, kind)
SELECT b.id, 'OPENING_ANCHOR'
FROM account_balance_entries b
WHERE b.transaction_id IS NULL
  AND b.account_id IS NOT NULL;

CREATE INDEX idx_entries_account_id_date
    ON entries (account_id, date);
CREATE INDEX idx_entries_external_id
    ON entries (external_id);

-- Envers revision table
-- (com.cycrilabs.vuestra.accounting.core.audit.entity.RevisionInfo extends RevisionMapping).
CREATE SEQUENCE revision_info_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE revision_info
(
    id        INTEGER NOT NULL,
    timestamp BIGINT  NOT NULL,
    modifier  VARCHAR(255),

    CONSTRAINT pk_revision_info PRIMARY KEY (id)
);

-- Envers audit tables. 'revend' is written by the ValidityAuditStrategy into the table of the
-- root entity; the columns of BaseEntity and the @NotAudited relations are not audited.
CREATE TABLE entries_aud
(
    id          UUID    NOT NULL,
    rev         INTEGER NOT NULL,
    revtype     SMALLINT,
    revend      INTEGER,
    date        DATE,
    time        TIME(6),
    amount      NUMERIC(19, 4),
    currency    VARCHAR(3),
    name        VARCHAR(255),
    notes       VARCHAR(32600),
    excluded    BOOLEAN,
    status      VARCHAR(255),
    external_id VARCHAR(255),
    import_id   UUID,

    CONSTRAINT pk_entries_aud PRIMARY KEY (rev, id),
    CONSTRAINT fk_entries_aud_rev FOREIGN KEY (rev) REFERENCES revision_info (id)
);

CREATE TABLE transactions_aud
(
    id   UUID    NOT NULL,
    rev  INTEGER NOT NULL,
    type VARCHAR(255),

    CONSTRAINT pk_transactions_aud PRIMARY KEY (rev, id),
    CONSTRAINT fk_transactions_aud_entries_aud FOREIGN KEY (rev, id) REFERENCES entries_aud (rev, id)
);

CREATE TABLE valuations_aud
(
    id   UUID    NOT NULL,
    rev  INTEGER NOT NULL,
    kind VARCHAR(255),

    CONSTRAINT pk_valuations_aud PRIMARY KEY (rev, id),
    CONSTRAINT fk_valuations_aud_entries_aud FOREIGN KEY (rev, id) REFERENCES entries_aud (rev, id)
);

CREATE TABLE transaction_items_aud
(
    id             UUID    NOT NULL,
    rev            INTEGER NOT NULL,
    revtype        SMALLINT,
    revend         INTEGER,
    amount         NUMERIC(19, 4),
    description    VARCHAR(255),
    transaction_id UUID,

    CONSTRAINT pk_transaction_items_aud PRIMARY KEY (rev, id),
    CONSTRAINT fk_transaction_items_aud_rev FOREIGN KEY (rev) REFERENCES revision_info (id)
);
