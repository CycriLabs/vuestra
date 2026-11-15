-- Job repository of JBeret, the batch runtime: the technical history of all job executions.
-- Same tables as JBeret's sql/jberet-postgresql.ddl, created by Flyway so that JBeret does not
-- create them itself. The schema is created by Flyway and is the current schema of the
-- batch-processing datasource (currentSchema in its JDBC URL), which JBeret's unqualified
-- statements use.

CREATE TABLE job_instance
(
    jobinstanceid   BIGSERIAL NOT NULL,
    version         INTEGER,
    jobname         VARCHAR(512),
    applicationname VARCHAR(512),

    CONSTRAINT pk_job_instance PRIMARY KEY (jobinstanceid)
);

CREATE TABLE job_execution
(
    jobexecutionid  BIGSERIAL NOT NULL,
    jobinstanceid   BIGINT    NOT NULL,
    version         INTEGER,
    createtime      TIMESTAMPTZ,
    starttime       TIMESTAMPTZ,
    endtime         TIMESTAMPTZ,
    lastupdatedtime TIMESTAMPTZ,
    batchstatus     VARCHAR(30),
    exitstatus      VARCHAR(512),
    jobparameters   VARCHAR(3000),
    restartposition VARCHAR(255),

    CONSTRAINT pk_job_execution PRIMARY KEY (jobexecutionid),
    CONSTRAINT fk_job_execution_job_instance FOREIGN KEY (jobinstanceid)
        REFERENCES job_instance (jobinstanceid) ON DELETE CASCADE
);

CREATE TABLE step_execution
(
    stepexecutionid      BIGSERIAL NOT NULL,
    jobexecutionid       BIGINT    NOT NULL,
    version              INTEGER,
    stepname             VARCHAR(255),
    starttime            TIMESTAMPTZ,
    endtime              TIMESTAMPTZ,
    batchstatus          VARCHAR(30),
    exitstatus           VARCHAR(512),
    executionexception   VARCHAR(2048),
    persistentuserdata   BYTEA,
    readcount            INTEGER,
    writecount           INTEGER,
    commitcount          INTEGER,
    rollbackcount        INTEGER,
    readskipcount        INTEGER,
    processskipcount     INTEGER,
    filtercount          INTEGER,
    writeskipcount       INTEGER,
    readercheckpointinfo BYTEA,
    writercheckpointinfo BYTEA,

    CONSTRAINT pk_step_execution PRIMARY KEY (stepexecutionid),
    CONSTRAINT fk_step_execution_job_execution FOREIGN KEY (jobexecutionid)
        REFERENCES job_execution (jobexecutionid) ON DELETE CASCADE
);

CREATE TABLE partition_execution
(
    partitionexecutionid INTEGER NOT NULL,
    stepexecutionid      BIGINT  NOT NULL,
    version              INTEGER,
    batchstatus          VARCHAR(30),
    exitstatus           VARCHAR(512),
    executionexception   VARCHAR(2048),
    persistentuserdata   BYTEA,
    readercheckpointinfo BYTEA,
    writercheckpointinfo BYTEA,

    CONSTRAINT pk_partition_execution PRIMARY KEY (partitionexecutionid, stepexecutionid),
    CONSTRAINT fk_partition_execution_step_execution FOREIGN KEY (stepexecutionid)
        REFERENCES step_execution (stepexecutionid) ON DELETE CASCADE
);

-- The execution history is listed by job and status, newest first.
CREATE INDEX idx_job_instance_jobname ON job_instance (jobname);
CREATE INDEX idx_job_execution_instance ON job_execution (jobinstanceid);
CREATE INDEX idx_job_execution_status ON job_execution (batchstatus);
CREATE INDEX idx_job_execution_createtime ON job_execution (createtime);
CREATE INDEX idx_step_execution_job_execution ON step_execution (jobexecutionid);
