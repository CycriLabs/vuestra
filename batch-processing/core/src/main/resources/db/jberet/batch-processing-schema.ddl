-- JBeret runs this instead of its own DDL if its tables are missing, which on a new database is
-- the case at startup: JBeret initializes before Flyway migrates. The tables are created by
-- Flyway (db/migration/batch-processing), JBeret only makes sure that their schema exists.
CREATE SCHEMA IF NOT EXISTS batch_processing
