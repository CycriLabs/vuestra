-- Points in time are stored with a time zone. The existing values are UTC.

ALTER TABLE posts
    ALTER COLUMN created TYPE TIMESTAMP(6) WITH TIME ZONE USING created AT TIME ZONE 'UTC',
    ALTER COLUMN updated TYPE TIMESTAMP(6) WITH TIME ZONE USING updated AT TIME ZONE 'UTC';
