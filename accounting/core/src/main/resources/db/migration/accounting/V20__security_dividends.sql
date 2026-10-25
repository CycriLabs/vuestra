-- Dividends of securities read from a dividend data provider, past and announced, so the
-- dividend forecast works without calling the provider and survives its failures; an event is
-- identified by its security and ex date and is never deleted by a later read. The
-- synchronization records per security when it last tried to read the dividends, when it last
-- succeeded and why the last attempt failed.

-- com.cycrilabs.vuestra.accounting.core.dividends.entity.SecurityDividend
CREATE TABLE security_dividends
(
    -- BaseEntity
    id               UUID                        NOT NULL,
    creator          VARCHAR(255),
    created          TIMESTAMP(6),
    updated          TIMESTAMP(6),
    -- SecurityDividend
    security_id      UUID                        NOT NULL,
    ex_date          DATE                        NOT NULL,
    declaration_date DATE,
    record_date      DATE,
    payment_date     DATE,
    amount_per_share NUMERIC(19, 6)              NOT NULL,
    currency         VARCHAR(3)                  NOT NULL,
    status           VARCHAR(255)                NOT NULL,
    provider         VARCHAR(255)                NOT NULL,
    retrieved_at     TIMESTAMP(6) WITH TIME ZONE NOT NULL,

    CONSTRAINT pk_security_dividends PRIMARY KEY (id),
    CONSTRAINT uk_security_dividends_security_ex_date UNIQUE (security_id, ex_date),
    CONSTRAINT fk_security_dividends_security FOREIGN KEY (security_id) REFERENCES securities (id)
);

CREATE INDEX idx_security_dividends_payment_date
    ON security_dividends (COALESCE(payment_date, ex_date));

-- com.cycrilabs.vuestra.accounting.core.dividends.entity.DividendSyncState
CREATE TABLE dividend_sync_states
(
    -- BaseEntity
    id              UUID                        NOT NULL,
    creator         VARCHAR(255),
    created         TIMESTAMP(6),
    updated         TIMESTAMP(6),
    -- DividendSyncState
    security_id     UUID                        NOT NULL,
    last_attempt_at TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    last_success_at TIMESTAMP(6) WITH TIME ZONE,
    last_error      VARCHAR(32600),

    CONSTRAINT pk_dividend_sync_states PRIMARY KEY (id),
    CONSTRAINT uk_dividend_sync_states_security UNIQUE (security_id),
    CONSTRAINT fk_dividend_sync_states_security FOREIGN KEY (security_id) REFERENCES securities (id)
);
