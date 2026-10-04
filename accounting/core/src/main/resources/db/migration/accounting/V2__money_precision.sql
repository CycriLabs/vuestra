-- Financial primitives: amounts are stored with four decimal places (see Money.SCALE) and
-- currencies as ISO 4217 codes.

-- Amounts: NUMERIC(38, 2) -> NUMERIC(19, 4). Existing values keep their value, only the scale grows.
ALTER TABLE transactions
    ALTER COLUMN amount TYPE NUMERIC(19, 4);
ALTER TABLE transaction_items
    ALTER COLUMN amount TYPE NUMERIC(19, 4);
ALTER TABLE account_balance_entries
    ALTER COLUMN balance TYPE NUMERIC(19, 4),
    ALTER COLUMN change TYPE NUMERIC(19, 4);

-- Currencies: normalize existing values to upper case ISO codes before restricting the length.
-- Values that are not three letters long cannot be mapped automatically and abort the migration.
UPDATE accounts
SET currency = UPPER(TRIM(currency))
WHERE currency <> UPPER(TRIM(currency));

DO
$$
    BEGIN
        IF EXISTS (SELECT 1 FROM accounts WHERE currency !~ '^[A-Z]{3}$') THEN
            RAISE EXCEPTION 'accounts.currency contains values that are not ISO 4217 codes: %',
                (SELECT STRING_AGG(DISTINCT currency, ', ')
                 FROM accounts
                 WHERE currency !~ '^[A-Z]{3}$');
        END IF;
    END
$$;

ALTER TABLE accounts
    ALTER COLUMN currency TYPE VARCHAR(3);
