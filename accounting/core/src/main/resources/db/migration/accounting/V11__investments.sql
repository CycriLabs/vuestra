-- Investments: securities with their prices, trades as ledger entries of investment accounts
-- and daily holdings derived from the trades and prices.

-- com.cycrilabs.vuestra.accounting.core.investments.entity.Security
CREATE TABLE securities
(
    -- BaseEntity
    id                     UUID         NOT NULL,
    creator                VARCHAR(255),
    created                TIMESTAMP(6),
    updated                TIMESTAMP(6),
    -- Security
    ticker                 VARCHAR(255) NOT NULL,
    name                   VARCHAR(255) NOT NULL,
    exchange_operating_mic VARCHAR(4),
    country_code           VARCHAR(2),
    currency               VARCHAR(3)   NOT NULL,

    CONSTRAINT pk_securities PRIMARY KEY (id)
);

-- A ticker alone does not identify a security; the same ticker can denote different
-- instruments on different exchanges.
CREATE UNIQUE INDEX uk_securities_ticker_exchange
    ON securities (UPPER(ticker), COALESCE(exchange_operating_mic, ''));

-- com.cycrilabs.vuestra.accounting.core.investments.entity.SecurityPrice
CREATE TABLE security_prices
(
    -- BaseEntity
    id          UUID           NOT NULL,
    creator     VARCHAR(255),
    created     TIMESTAMP(6),
    updated     TIMESTAMP(6),
    -- SecurityPrice
    security_id UUID           NOT NULL,
    date        DATE           NOT NULL,
    price       NUMERIC(19, 6) NOT NULL,
    currency    VARCHAR(3)     NOT NULL,

    CONSTRAINT pk_security_prices PRIMARY KEY (id),
    CONSTRAINT uk_security_prices_security_date_currency UNIQUE (security_id, date, currency),
    CONSTRAINT fk_security_prices_security FOREIGN KEY (security_id) REFERENCES securities (id)
);

-- com.cycrilabs.vuestra.accounting.core.investments.entity.Trade
CREATE TABLE trades
(
    id          UUID           NOT NULL,
    security_id UUID           NOT NULL,
    qty         NUMERIC(24, 8) NOT NULL,
    price       NUMERIC(19, 6) NOT NULL,
    value       NUMERIC(19, 4) NOT NULL,
    fee         NUMERIC(19, 4) NOT NULL DEFAULT 0,

    CONSTRAINT pk_trades PRIMARY KEY (id),
    CONSTRAINT fk_trades_entry FOREIGN KEY (id) REFERENCES entries (id),
    CONSTRAINT fk_trades_security FOREIGN KEY (security_id) REFERENCES securities (id)
);

CREATE INDEX idx_trades_security_id
    ON trades (security_id);

-- Envers audit table of the trades; the security relation is not audited.
CREATE TABLE trades_aud
(
    id    UUID    NOT NULL,
    rev   INTEGER NOT NULL,
    qty   NUMERIC(24, 8),
    price NUMERIC(19, 6),
    value NUMERIC(19, 4),
    fee   NUMERIC(19, 4),

    CONSTRAINT pk_trades_aud PRIMARY KEY (rev, id),
    CONSTRAINT fk_trades_aud_entries_aud FOREIGN KEY (rev, id) REFERENCES entries_aud (rev, id)
);

-- com.cycrilabs.vuestra.accounting.core.investments.entity.Holding
CREATE TABLE holdings
(
    -- BaseEntity
    id          UUID           NOT NULL,
    creator     VARCHAR(255),
    created     TIMESTAMP(6),
    updated     TIMESTAMP(6),
    -- Holding
    account_id  UUID           NOT NULL,
    security_id UUID           NOT NULL,
    date        DATE           NOT NULL,
    qty         NUMERIC(24, 8) NOT NULL,
    price       NUMERIC(19, 6) NOT NULL,
    amount      NUMERIC(19, 4) NOT NULL,
    currency    VARCHAR(3)     NOT NULL,

    CONSTRAINT pk_holdings PRIMARY KEY (id),
    CONSTRAINT uk_holdings_account_security_date_currency
        UNIQUE (account_id, security_id, date, currency),
    CONSTRAINT fk_holdings_account FOREIGN KEY (account_id) REFERENCES accounts (id),
    CONSTRAINT fk_holdings_security FOREIGN KEY (security_id) REFERENCES securities (id)
);
