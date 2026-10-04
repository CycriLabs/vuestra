-- Rules enrich transactions automatically. Conditions form a tree (compound conditions are
-- parents of their nested conditions); actions change the matching transactions. Every change
-- of a rule is logged, and attributes the user changed manually are locked against rules.

-- com.cycrilabs.vuestra.accounting.core.rules.entity.Rule
CREATE TABLE rules
(
    -- BaseEntity
    id             UUID         NOT NULL,
    creator        VARCHAR(255),
    created        TIMESTAMP(6),
    updated        TIMESTAMP(6),
    -- Rule
    name           VARCHAR(255) NOT NULL,
    resource_type  VARCHAR(255) NOT NULL,
    effective_date DATE,
    active         BOOLEAN      NOT NULL,

    CONSTRAINT pk_rules PRIMARY KEY (id)
);

-- com.cycrilabs.vuestra.accounting.core.rules.entity.RuleCondition
-- The parent reference is checked at the end of the transaction, because conditions are
-- replaced as a whole and Hibernate does not delete them in tree order.
CREATE TABLE rule_conditions
(
    -- BaseEntity
    id             UUID         NOT NULL,
    creator        VARCHAR(255),
    created        TIMESTAMP(6),
    updated        TIMESTAMP(6),
    -- RuleCondition
    rule_id        UUID         NOT NULL,
    parent_id      UUID,
    condition_type VARCHAR(255) NOT NULL,
    operator       VARCHAR(255) NOT NULL,
    value          VARCHAR(255),
    position       INTEGER      NOT NULL,

    CONSTRAINT pk_rule_conditions PRIMARY KEY (id),
    CONSTRAINT fk_rule_conditions_rule FOREIGN KEY (rule_id) REFERENCES rules (id),
    CONSTRAINT fk_rule_conditions_parent FOREIGN KEY (parent_id) REFERENCES rule_conditions (id)
        DEFERRABLE INITIALLY DEFERRED
);

CREATE INDEX idx_rule_conditions_rule_id
    ON rule_conditions (rule_id);

-- com.cycrilabs.vuestra.accounting.core.rules.entity.RuleAction
CREATE TABLE rule_actions
(
    -- BaseEntity
    id          UUID         NOT NULL,
    creator     VARCHAR(255),
    created     TIMESTAMP(6),
    updated     TIMESTAMP(6),
    -- RuleAction
    rule_id     UUID         NOT NULL,
    action_type VARCHAR(255) NOT NULL,
    value       VARCHAR(255) NOT NULL,
    position    INTEGER      NOT NULL,

    CONSTRAINT pk_rule_actions PRIMARY KEY (id),
    CONSTRAINT fk_rule_actions_rule FOREIGN KEY (rule_id) REFERENCES rules (id)
);

CREATE INDEX idx_rule_actions_rule_id
    ON rule_actions (rule_id);

-- com.cycrilabs.vuestra.accounting.core.rules.entity.RuleApplication
-- The rule name is kept, so that the log stays readable after the rule was deleted.
CREATE TABLE rule_applications
(
    -- BaseEntity
    id        UUID           NOT NULL,
    creator   VARCHAR(255),
    created   TIMESTAMP(6),
    updated   TIMESTAMP(6),
    -- RuleApplication
    rule_id   UUID,
    rule_name VARCHAR(255)   NOT NULL,
    entry_id  UUID           NOT NULL,
    changes   VARCHAR(32600) NOT NULL,

    CONSTRAINT pk_rule_applications PRIMARY KEY (id),
    CONSTRAINT fk_rule_applications_rule FOREIGN KEY (rule_id) REFERENCES rules (id),
    CONSTRAINT fk_rule_applications_entry FOREIGN KEY (entry_id) REFERENCES entries (id)
);

CREATE INDEX idx_rule_applications_entry_id
    ON rule_applications (entry_id);

-- com.cycrilabs.vuestra.accounting.core.entries.entity.Entry
ALTER TABLE entries
    ADD COLUMN locked_attributes VARCHAR(255)[] NOT NULL DEFAULT '{}';

-- Category and merchant changes of transactions are audited by ID from now on.
ALTER TABLE transactions_aud
    ADD COLUMN category_id UUID,
    ADD COLUMN merchant_id UUID;
ALTER TABLE transaction_items_aud
    ADD COLUMN category_id UUID;
