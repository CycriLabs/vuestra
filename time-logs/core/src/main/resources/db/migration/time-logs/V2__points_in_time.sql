-- Points in time are stored with a time zone. The existing values are UTC.

ALTER TABLE time_log
    ALTER COLUMN created TYPE TIMESTAMP(6) WITH TIME ZONE USING created AT TIME ZONE 'UTC',
    ALTER COLUMN updated TYPE TIMESTAMP(6) WITH TIME ZONE USING updated AT TIME ZONE 'UTC',
    ALTER COLUMN start_time TYPE TIMESTAMP(6) WITH TIME ZONE USING start_time AT TIME ZONE 'UTC',
    ALTER COLUMN end_time TYPE TIMESTAMP(6) WITH TIME ZONE USING end_time AT TIME ZONE 'UTC';
