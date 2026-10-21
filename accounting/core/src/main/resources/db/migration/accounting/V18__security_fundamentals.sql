-- Latest key figures per security read from a market-data provider, so they can be served without
-- asking the provider on every request; the snapshot of a security is replaced by every newer one.

-- com.cycrilabs.vuestra.accounting.core.marketdata.entity.SecurityFundamentals
CREATE TABLE security_fundamentals
(
    -- BaseEntity
    id                   UUID                     NOT NULL,
    creator              VARCHAR(255),
    created              TIMESTAMP(6),
    updated              TIMESTAMP(6),
    -- SecurityFundamentals
    security_id          UUID                     NOT NULL,
    provider             VARCHAR(255)             NOT NULL,
    symbol               VARCHAR(255),
    currency             VARCHAR(3),
    price                NUMERIC(19, 6),
    market_cap           NUMERIC(24, 4),
    trailing_pe          NUMERIC(19, 6),
    forward_pe           NUMERIC(19, 6),
    price_to_sales       NUMERIC(19, 6),
    price_to_book        NUMERIC(19, 6),
    peg_ratio            NUMERIC(19, 6),
    enterprise_to_ebitda NUMERIC(19, 6),
    dividend_yield       NUMERIC(19, 6),
    trailing_eps         NUMERIC(19, 6),
    beta                 NUMERIC(19, 6),
    fifty_two_week_high  NUMERIC(19, 6),
    fifty_two_week_low   NUMERIC(19, 6),
    profit_margin        NUMERIC(19, 6),
    return_on_equity     NUMERIC(19, 6),
    sector               VARCHAR(255),
    industry             VARCHAR(255),
    retrieved_at         TIMESTAMP(6) WITH TIME ZONE NOT NULL,

    CONSTRAINT pk_security_fundamentals PRIMARY KEY (id),
    CONSTRAINT uk_security_fundamentals_security UNIQUE (security_id),
    CONSTRAINT fk_security_fundamentals_security FOREIGN KEY (security_id) REFERENCES securities (id)
);
