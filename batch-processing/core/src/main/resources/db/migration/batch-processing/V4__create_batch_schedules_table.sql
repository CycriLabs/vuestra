-- Schedules of the batch jobs, the source of truth for Quartz: each enabled schedule has one job
-- and cron trigger in the Quartz tables with the schedule id as name.

-- com.cycrilabs.vuestra.batch.processing.core.schedules.entity.BatchSchedule
CREATE TABLE batch_schedules
(
    id              UUID         NOT NULL,
    creator         VARCHAR(255),
    created         TIMESTAMP(6),
    updated         TIMESTAMP(6),
    name            VARCHAR(255) NOT NULL,
    job_name        VARCHAR(255) NOT NULL,
    cron_expression VARCHAR(120) NOT NULL,
    time_zone       VARCHAR(80)  NOT NULL,
    enabled         BOOLEAN      NOT NULL,
    parameters      JSONB        NOT NULL DEFAULT '{}',

    CONSTRAINT pk_batch_schedules PRIMARY KEY (id)
);

CREATE INDEX idx_batch_schedules_job_name ON batch_schedules (job_name);
