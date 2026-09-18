-- Tables for the accounting domain (com.cycrilabs.vuestra.accounting.core).
-- The schema is created and set as default by Flyway (quarkus.flyway.accounting.schemas=accounting).

-- com.cycrilabs.vuestra.accounting.core.institutions.entity.Institution
CREATE TABLE institutions
(
    -- BaseEntity
    id       UUID         NOT NULL,
    creator  VARCHAR(255),
    created  TIMESTAMP(6),
    updated  TIMESTAMP(6),
    -- Institution
    name     VARCHAR(255) NOT NULL,
    type     VARCHAR(255) NOT NULL,
    color    VARCHAR(255) NOT NULL,
    icon_url VARCHAR(255),

    CONSTRAINT pk_institutions PRIMARY KEY (id)
);

-- com.cycrilabs.vuestra.accounting.core.merchants.entity.Merchant
CREATE TABLE merchants
(
    -- BaseEntity
    id       UUID         NOT NULL,
    creator  VARCHAR(255),
    created  TIMESTAMP(6),
    updated  TIMESTAMP(6),
    -- Merchant
    name     VARCHAR(255) NOT NULL,
    color    VARCHAR(255) NOT NULL,
    icon_url VARCHAR(255),

    CONSTRAINT pk_merchants PRIMARY KEY (id)
);

-- com.cycrilabs.vuestra.accounting.core.accounts.entity.Account
CREATE TABLE accounts
(
    -- BaseEntity
    id             UUID           NOT NULL,
    creator        VARCHAR(255),
    created        TIMESTAMP(6),
    updated        TIMESTAMP(6),
    -- Account
    name           VARCHAR(255)   NOT NULL,
    description    VARCHAR(32600),
    currency       VARCHAR(255)   NOT NULL,
    status         VARCHAR(255)   NOT NULL,
    institution_id UUID,

    CONSTRAINT pk_accounts PRIMARY KEY (id)
);

-- com.cycrilabs.vuestra.accounting.core.categories.entity.Category
-- 'parent' is mapped as @OneToOne, hence the unique constraint on the parent reference.
CREATE TABLE categories
(
    -- BaseEntity
    id        UUID         NOT NULL,
    creator   VARCHAR(255),
    created   TIMESTAMP(6),
    updated   TIMESTAMP(6),
    -- Category
    name      VARCHAR(255) NOT NULL,
    color     VARCHAR(255) NOT NULL,
    icon      VARCHAR(255) NOT NULL,
    parent_id UUID,

    CONSTRAINT pk_categories PRIMARY KEY (id),
    CONSTRAINT uk_categories_parent UNIQUE (parent_id)
);

-- com.cycrilabs.vuestra.accounting.core.tags.entity.Tag
CREATE TABLE tags
(
    -- BaseEntity
    id      UUID         NOT NULL,
    creator VARCHAR(255),
    created TIMESTAMP(6),
    updated TIMESTAMP(6),
    -- Tag
    name    VARCHAR(255) NOT NULL,
    color   VARCHAR(255) NOT NULL,

    CONSTRAINT pk_tags PRIMARY KEY (id)
);

-- com.cycrilabs.vuestra.accounting.core.tags.entity.Taggable
CREATE TABLE taggables
(
    -- BaseEntity
    id          UUID         NOT NULL,
    creator     VARCHAR(255),
    created     TIMESTAMP(6),
    updated     TIMESTAMP(6),
    -- Taggable
    tag_id      UUID         NOT NULL,
    taggable_id UUID         NOT NULL,
    type        VARCHAR(255) NOT NULL,

    CONSTRAINT pk_taggables PRIMARY KEY (id),
    CONSTRAINT uk_taggable_id_type UNIQUE (tag_id, taggable_id, type)
);

-- com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction
CREATE TABLE transactions
(
    -- BaseEntity
    id          UUID           NOT NULL,
    creator     VARCHAR(255),
    created     TIMESTAMP(6),
    updated     TIMESTAMP(6),
    -- Transaction
    type        VARCHAR(255)   NOT NULL,
    status      VARCHAR(255)   NOT NULL,
    amount      NUMERIC(38, 2) NOT NULL,
    issue_date  TIMESTAMP(6)   NOT NULL,
    description VARCHAR(255)   NOT NULL,
    account_id  UUID,
    category_id UUID,
    merchant_id UUID,

    CONSTRAINT pk_transactions PRIMARY KEY (id)
);

-- com.cycrilabs.vuestra.accounting.core.transactions.entity.TransactionItem
CREATE TABLE transaction_items
(
    -- BaseEntity
    id             UUID           NOT NULL,
    creator        VARCHAR(255),
    created        TIMESTAMP(6),
    updated        TIMESTAMP(6),
    -- TransactionItem
    amount         NUMERIC(38, 2) NOT NULL,
    description    VARCHAR(255),
    transaction_id UUID,
    category_id    UUID,

    CONSTRAINT pk_transaction_items PRIMARY KEY (id)
);

-- com.cycrilabs.vuestra.accounting.core.transactions.entity.AccountBalanceEntry
CREATE TABLE account_balance_entries
(
    -- BaseEntity
    id             UUID           NOT NULL,
    creator        VARCHAR(255),
    created        TIMESTAMP(6),
    updated        TIMESTAMP(6),
    -- AccountBalanceEntry
    balance        NUMERIC(38, 2) NOT NULL,
    change         NUMERIC(38, 2) NOT NULL,
    account_id     UUID,
    transaction_id UUID,

    CONSTRAINT pk_account_balance_entries PRIMARY KEY (id)
);

-- Foreign keys; the names are the ones declared by the @ForeignKey annotations.
ALTER TABLE accounts
    ADD CONSTRAINT fk_institution FOREIGN KEY (institution_id) REFERENCES institutions (id);
ALTER TABLE categories
    ADD CONSTRAINT fk_parent_category FOREIGN KEY (parent_id) REFERENCES categories (id);
ALTER TABLE taggables
    ADD CONSTRAINT fk_tag FOREIGN KEY (tag_id) REFERENCES tags (id);
ALTER TABLE transactions
    ADD CONSTRAINT fk_account FOREIGN KEY (account_id) REFERENCES accounts (id);
ALTER TABLE transactions
    ADD CONSTRAINT fk_category FOREIGN KEY (category_id) REFERENCES categories (id);
ALTER TABLE transactions
    ADD CONSTRAINT fk_merchant FOREIGN KEY (merchant_id) REFERENCES merchants (id);
ALTER TABLE transaction_items
    ADD CONSTRAINT fk_transaction FOREIGN KEY (transaction_id) REFERENCES transactions (id);
ALTER TABLE transaction_items
    ADD CONSTRAINT fk_category FOREIGN KEY (category_id) REFERENCES categories (id);
ALTER TABLE account_balance_entries
    ADD CONSTRAINT fk_account FOREIGN KEY (account_id) REFERENCES accounts (id);
ALTER TABLE account_balance_entries
    ADD CONSTRAINT fk_transaction FOREIGN KEY (transaction_id) REFERENCES transactions (id);

-- Name declared by the @Index annotation on Transaction.
CREATE INDEX idx_issue_data
    ON transactions (issue_date);

CREATE INDEX idx_accounts_institution_id
    ON accounts (institution_id);
CREATE INDEX idx_transactions_account_id
    ON transactions (account_id);
CREATE INDEX idx_transactions_category_id
    ON transactions (category_id);
CREATE INDEX idx_transactions_merchant_id
    ON transactions (merchant_id);
CREATE INDEX idx_transaction_items_transaction_id
    ON transaction_items (transaction_id);
CREATE INDEX idx_transaction_items_category_id
    ON transaction_items (category_id);
CREATE INDEX idx_account_balance_entries_account_id
    ON account_balance_entries (account_id);
CREATE INDEX idx_account_balance_entries_transaction_id
    ON account_balance_entries (transaction_id);
-- Taggables are resolved from the tagged object as well.
CREATE INDEX idx_taggables_taggable
    ON taggables (taggable_id, type);
