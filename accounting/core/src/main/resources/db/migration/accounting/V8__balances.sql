-- Balance engine: daily balances per account are calculated from the entries (see
-- BalanceCalculator) and replace the running balance entries. The balances are filled by the
-- application on startup (BalancesInitializer), because the calculation is not expressible in SQL.

-- com.cycrilabs.vuestra.accounting.core.accounts.entity.Account
ALTER TABLE accounts
    ADD COLUMN balance      NUMERIC(19, 4) NOT NULL DEFAULT 0,
    ADD COLUMN cash_balance NUMERIC(19, 4) NOT NULL DEFAULT 0;

-- com.cycrilabs.vuestra.accounting.core.balances.entity.Balance
CREATE TABLE balances
(
    -- BaseEntity
    id                     UUID           NOT NULL,
    creator                VARCHAR(255),
    created                TIMESTAMP(6),
    updated                TIMESTAMP(6),
    -- Balance
    account_id             UUID           NOT NULL,
    date                   DATE           NOT NULL,
    currency               VARCHAR(3)     NOT NULL,
    start_cash_balance     NUMERIC(19, 4) NOT NULL,
    start_non_cash_balance NUMERIC(19, 4) NOT NULL,
    cash_inflows           NUMERIC(19, 4) NOT NULL,
    cash_outflows          NUMERIC(19, 4) NOT NULL,
    non_cash_inflows       NUMERIC(19, 4) NOT NULL,
    non_cash_outflows      NUMERIC(19, 4) NOT NULL,
    net_market_flows       NUMERIC(19, 4) NOT NULL,
    cash_adjustments       NUMERIC(19, 4) NOT NULL,
    non_cash_adjustments   NUMERIC(19, 4) NOT NULL,
    cash_balance           NUMERIC(19, 4) NOT NULL,
    non_cash_balance       NUMERIC(19, 4) NOT NULL,
    balance                NUMERIC(19, 4) NOT NULL,

    CONSTRAINT pk_balances PRIMARY KEY (id),
    CONSTRAINT uk_balances_account_date UNIQUE (account_id, date),
    CONSTRAINT fk_balances_account FOREIGN KEY (account_id) REFERENCES accounts (id)
);

-- The running balance entries are replaced by the balances. Initial balances were migrated to
-- opening valuations in V4; all other entries are derived from the transactions.
DROP TABLE account_balance_entries;
