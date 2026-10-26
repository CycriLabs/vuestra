-- Earnings announcements of securities read from an earnings data provider, upcoming and
-- reported, so the earnings calendar works without calling the provider and survives its
-- failures. Providers identify a fiscal quarter by its last day, by fiscal year and quarter or by
-- both, so the quarter is matched in the application and not by a unique constraint; an event
-- is never deleted by a later read. The synchronization records per security when it last tried
-- to read the earnings, when it last succeeded and why the last attempt failed.

-- com.cycrilabs.vuestra.accounting.core.earnings.entity.EarningsEvent
CREATE TABLE earnings_events
(
    -- BaseEntity
    id                  UUID                        NOT NULL,
    creator             VARCHAR(255),
    created             TIMESTAMP(6),
    updated             TIMESTAMP(6),
    -- EarningsEvent
    security_id         UUID                        NOT NULL,
    fiscal_period_end   DATE,
    fiscal_year         INTEGER,
    fiscal_quarter      INTEGER,
    announcement_date   DATE                        NOT NULL,
    announcement_timing VARCHAR(255)                NOT NULL,
    estimated_eps       NUMERIC(19, 6),
    reported_eps        NUMERIC(19, 6),
    surprise            NUMERIC(19, 6),
    surprise_percent    NUMERIC(19, 6),
    estimated_revenue   NUMERIC(24, 2),
    reported_revenue    NUMERIC(24, 2),
    currency            VARCHAR(3)                  NOT NULL,
    status              VARCHAR(255)                NOT NULL,
    provider            VARCHAR(255)                NOT NULL,
    retrieved_at        TIMESTAMP(6) WITH TIME ZONE NOT NULL,

    CONSTRAINT pk_earnings_events PRIMARY KEY (id),
    CONSTRAINT fk_earnings_events_security FOREIGN KEY (security_id) REFERENCES securities (id)
);

CREATE INDEX idx_earnings_events_security_announcement
    ON earnings_events (security_id, announcement_date);
CREATE INDEX idx_earnings_events_announcement ON earnings_events (announcement_date);

-- com.cycrilabs.vuestra.accounting.core.earnings.entity.EarningsSyncState
CREATE TABLE earnings_sync_states
(
    -- BaseEntity
    id              UUID                        NOT NULL,
    creator         VARCHAR(255),
    created         TIMESTAMP(6),
    updated         TIMESTAMP(6),
    -- EarningsSyncState
    security_id     UUID                        NOT NULL,
    last_attempt_at TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    last_success_at TIMESTAMP(6) WITH TIME ZONE,
    last_error      VARCHAR(32600),

    CONSTRAINT pk_earnings_sync_states PRIMARY KEY (id),
    CONSTRAINT uk_earnings_sync_states_security UNIQUE (security_id),
    CONSTRAINT fk_earnings_sync_states_security FOREIGN KEY (security_id) REFERENCES securities (id)
);
