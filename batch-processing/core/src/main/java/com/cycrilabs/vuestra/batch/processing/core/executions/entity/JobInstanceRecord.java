package com.cycrilabs.vuestra.batch.processing.core.executions.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.Immutable;

import lombok.Getter;

/**
 * Read-only view of a job instance in JBeret's job repository; JBeret writes it.
 */
@Getter
@Entity
@Immutable
@Table(name = "job_instance")
public class JobInstanceRecord {
    @Id
    @Column(name = "jobinstanceid")
    private Long id;
    @Column(name = "jobname")
    private String jobName;
}
