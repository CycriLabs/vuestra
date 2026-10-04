-- Exchange rates convert amounts into the reporting currency: 1 from_currency = rate
-- to_currency, valid from the date on until the next rate of the same pair.

-- com.cycrilabs.vuestra.accounting.core.exchangerates.entity.ExchangeRate
CREATE TABLE exchange_rates
(
    -- BaseEntity
    id            UUID           NOT NULL,
    creator       VARCHAR(255),
    created       TIMESTAMP(6),
    updated       TIMESTAMP(6),
    -- ExchangeRate
    from_currency VARCHAR(3)     NOT NULL,
    to_currency   VARCHAR(3)     NOT NULL,
    date          DATE           NOT NULL,
    rate          NUMERIC(19, 10) NOT NULL,

    CONSTRAINT pk_exchange_rates PRIMARY KEY (id),
    CONSTRAINT uk_exchange_rates_pair_date UNIQUE (from_currency, to_currency, date),
    CONSTRAINT ck_exchange_rates_currencies CHECK (from_currency <> to_currency),
    CONSTRAINT ck_exchange_rates_rate CHECK (rate > 0)
);
