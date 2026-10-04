-- Monthly budgets: the planned spending and income of a month and the allocations to root
-- expense categories. Actual amounts are calculated from the ledger and never stored.

-- com.cycrilabs.vuestra.accounting.core.budgets.entity.Budget
CREATE TABLE budgets
(
    -- BaseEntity
    id                UUID       NOT NULL,
    creator           VARCHAR(255),
    created           TIMESTAMP(6),
    updated           TIMESTAMP(6),
    -- Budget
    start_date        DATE       NOT NULL,
    end_date          DATE       NOT NULL,
    currency          VARCHAR(3) NOT NULL,
    budgeted_spending NUMERIC(19, 4),
    expected_income   NUMERIC(19, 4),

    CONSTRAINT pk_budgets PRIMARY KEY (id),
    CONSTRAINT uk_budgets_period UNIQUE (start_date, end_date)
);

-- com.cycrilabs.vuestra.accounting.core.budgets.entity.BudgetCategory
CREATE TABLE budget_categories
(
    -- BaseEntity
    id                UUID           NOT NULL,
    creator           VARCHAR(255),
    created           TIMESTAMP(6),
    updated           TIMESTAMP(6),
    -- BudgetCategory
    budget_id         UUID           NOT NULL,
    category_id       UUID           NOT NULL,
    budgeted_spending NUMERIC(19, 4) NOT NULL,

    CONSTRAINT pk_budget_categories PRIMARY KEY (id),
    CONSTRAINT uk_budget_categories_budget_category UNIQUE (budget_id, category_id),
    CONSTRAINT fk_budget_categories_budget FOREIGN KEY (budget_id) REFERENCES budgets (id),
    CONSTRAINT fk_budget_categories_category FOREIGN KEY (category_id) REFERENCES categories (id)
);

CREATE INDEX idx_budget_categories_category_id
    ON budget_categories (category_id);
