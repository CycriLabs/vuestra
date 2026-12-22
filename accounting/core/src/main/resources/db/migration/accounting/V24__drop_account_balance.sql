-- The current balance of an account is read from its daily balances. The stored one was only
-- updated when an entry changed, so it missed entries dated in the future once their day arrived.

-- com.cycrilabs.vuestra.accounting.core.accounts.entity.Account
ALTER TABLE accounts
    DROP COLUMN balance,
    DROP COLUMN cash_balance;
