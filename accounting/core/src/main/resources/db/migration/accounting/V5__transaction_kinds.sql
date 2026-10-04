-- Transaction kinds replace transaction types (see TransactionKind). Transfers become funds
-- movements; the outflow legs of former transfers into liabilities cannot be told apart from
-- plain funds movements here and are re-classified when transfers are linked.

-- com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction
ALTER TABLE transactions
    RENAME COLUMN type TO kind;
UPDATE transactions
SET kind = CASE kind WHEN 'TRANSFER' THEN 'FUNDS_MOVEMENT' ELSE 'STANDARD' END;

ALTER TABLE transactions_aud
    RENAME COLUMN type TO kind;
UPDATE transactions_aud
SET kind = CASE kind WHEN 'TRANSFER' THEN 'FUNDS_MOVEMENT' ELSE 'STANDARD' END
WHERE kind IS NOT NULL;
