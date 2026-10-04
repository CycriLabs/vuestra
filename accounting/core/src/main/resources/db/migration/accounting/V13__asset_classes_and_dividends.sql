-- Investment activities: securities get an ISIN and an asset class, valuable assets an asset
-- class, and trades a stored type so that dividends can be told apart from buys and sells.

-- com.cycrilabs.vuestra.accounting.core.investments.entity.Security
ALTER TABLE securities
    ADD COLUMN isin            VARCHAR(12),
    ADD COLUMN asset_class     VARCHAR(255),
    ADD COLUMN asset_sub_class VARCHAR(255);

-- An ISIN identifies exactly one security.
CREATE UNIQUE INDEX uk_securities_isin
    ON securities (isin)
    WHERE isin IS NOT NULL;

-- com.cycrilabs.vuestra.accounting.core.accounts.entity.Account
ALTER TABLE accounts
    ADD COLUMN asset_class     VARCHAR(255),
    ADD COLUMN asset_sub_class VARCHAR(255);

UPDATE accounts
SET asset_class = 'REAL_ESTATE'
WHERE type = 'PROPERTY';

-- com.cycrilabs.vuestra.accounting.core.investments.entity.Trade
-- Until now, the type was derived from the sign of the quantity.
ALTER TABLE trades
    ADD COLUMN type VARCHAR(255);
UPDATE trades
SET type = CASE WHEN qty < 0 THEN 'SELL' ELSE 'BUY' END;
ALTER TABLE trades
    ALTER COLUMN type SET NOT NULL;

ALTER TABLE trades_aud
    ADD COLUMN type VARCHAR(255);
UPDATE trades_aud
SET type = CASE WHEN qty < 0 THEN 'SELL' ELSE 'BUY' END
WHERE qty IS NOT NULL;
