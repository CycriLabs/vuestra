-- Jobs whose default schedule was created, so that it is created only once: a default schedule
-- the users deleted or changed stays that way.

CREATE TABLE batch_default_schedules
(
    job_name    VARCHAR(255) NOT NULL,
    schedule_id UUID         NOT NULL,
    created     TIMESTAMP(6) WITH TIME ZONE NOT NULL,

    CONSTRAINT pk_batch_default_schedules PRIMARY KEY (job_name)
);
