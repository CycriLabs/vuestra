-- Security prices are entered manually or retrieved from a market-data provider. The source tells
-- them apart; a provider price never overwrites a manual price of the same day. The price time is
-- the time a provider quoted the price at; manual prices have none.

-- com.cycrilabs.vuestra.accounting.core.investments.entity.SecurityPrice
ALTER TABLE security_prices
    ADD COLUMN price_time TIMESTAMP(6) WITH TIME ZONE,
    ADD COLUMN source     VARCHAR(255);
UPDATE security_prices
SET source = 'MANUAL';
ALTER TABLE security_prices
    ALTER COLUMN source SET NOT NULL;
