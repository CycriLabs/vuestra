-- Points in time are stored with a time zone. The existing values are UTC.

ALTER TABLE comment
    ALTER COLUMN created TYPE TIMESTAMP(6) WITH TIME ZONE USING created AT TIME ZONE 'UTC',
    ALTER COLUMN updated TYPE TIMESTAMP(6) WITH TIME ZONE USING updated AT TIME ZONE 'UTC';

ALTER TABLE related_entity
    ALTER COLUMN created TYPE TIMESTAMP(6) WITH TIME ZONE USING created AT TIME ZONE 'UTC',
    ALTER COLUMN updated TYPE TIMESTAMP(6) WITH TIME ZONE USING updated AT TIME ZONE 'UTC';
