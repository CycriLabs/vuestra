-- Exchange rates are synchronized from a provider. The source tells synchronized rates apart from
-- manually maintained ones, which the synchronization never overwrites.

-- com.cycrilabs.vuestra.accounting.core.exchangerates.entity.ExchangeRate
ALTER TABLE exchange_rates
    ADD COLUMN source VARCHAR(255);
UPDATE exchange_rates
SET source = 'MANUAL';
ALTER TABLE exchange_rates
    ALTER COLUMN source SET NOT NULL;
