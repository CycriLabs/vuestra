-- Table for the time-logs domain (com.cycrilabs.vuestra.timelogs.core.logs.entity.TimeLog).
-- The schema is created and set as default by Flyway (quarkus.flyway.time-logs.schemas=time_logs).
CREATE TABLE time_log
(
    -- BaseEntity
    id                  UUID           NOT NULL,
    creator             VARCHAR(255),
    created             TIMESTAMP(6),
    updated             TIMESTAMP(6),
    -- BusinessRelationEntity
    business_type       VARCHAR(255)   NOT NULL,
    business_identifier VARCHAR(255)   NOT NULL,
    -- TimeLog
    user_id             VARCHAR(255)   NOT NULL,
    business_module     VARCHAR(255)   NOT NULL,
    start_time          TIMESTAMP(6)   NOT NULL,
    end_time            TIMESTAMP(6),
    description         VARCHAR(32600),

    CONSTRAINT pk_time_log PRIMARY KEY (id)
);

-- Time logs are looked up by the business object they belong to and by user.
CREATE INDEX idx_time_log_business_relation
    ON time_log (business_module, business_type, business_identifier);
CREATE INDEX idx_time_log_user_id
    ON time_log (user_id, start_time);
