package com.cycrilabs.vuestra.batch.processing.core.schedules.entity;

import java.util.HashMap;
import java.util.Map;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Schedule of a batch job: the source of truth for its Quartz trigger.
 */
@Getter
@Setter
@Entity
@Table(name = "batch_schedules")
public class BatchSchedule extends BaseEntity {
    @NotNull
    private String name;
    @NotNull
    private String jobName;
    /**
     * Quartz cron expression.
     */
    @NotNull
    private String cronExpression;
    /**
     * IANA time zone of the cron expression.
     */
    @NotNull
    private String timeZone;
    private boolean enabled;
    /**
     * Normalized values of the parameters set in the schedule; parameters without a value get
     * their default when the schedule fires, so changed defaults apply.
     */
    @NotNull
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> parameters = new HashMap<>();
}
