-- The price synchronization records per security when it last tried to read the price, when it
-- last succeeded and why the last attempt failed; the error is cleared by a successful attempt.

-- com.cycrilabs.vuestra.accounting.core.investments.entity.Security
ALTER TABLE securities
    ADD COLUMN price_sync_last_attempt_at TIMESTAMP(6) WITH TIME ZONE,
    ADD COLUMN price_sync_last_success_at TIMESTAMP(6) WITH TIME ZONE,
    ADD COLUMN price_sync_last_error      VARCHAR(32600);
