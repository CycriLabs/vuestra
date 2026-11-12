-- Origin of the job executions started by the batch management; everything else about an
-- execution is read from JBeret's job_execution, keyed by the same id.

-- com.cycrilabs.vuestra.batch.processing.core.executions.entity.BatchExecution
CREATE TABLE batch_executions
(
    execution_id BIGINT       NOT NULL,
    source       VARCHAR(255) NOT NULL,
    schedule_id  UUID,
    started_by   VARCHAR(255),
    restart_of   BIGINT,
    created      TIMESTAMP(6) WITH TIME ZONE,

    CONSTRAINT pk_batch_executions PRIMARY KEY (execution_id),
    CONSTRAINT fk_batch_executions_job_execution FOREIGN KEY (execution_id)
        REFERENCES job_execution (jobexecutionid) ON DELETE CASCADE
);

CREATE INDEX idx_batch_executions_schedule ON batch_executions (schedule_id);
