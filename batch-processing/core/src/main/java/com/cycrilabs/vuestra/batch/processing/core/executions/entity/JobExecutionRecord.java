package com.cycrilabs.vuestra.batch.processing.core.executions.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import org.hibernate.annotations.Immutable;

import lombok.Getter;

/**
 * Read-only view of a job execution in JBeret's job repository, for filtering and paging the
 * execution history; JBeret writes it.
 */
@Getter
@Entity
@Immutable
@Table(name = "job_execution")
public class JobExecutionRecord {
    @Id
    @Column(name = "jobexecutionid")
    private Long id;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "jobinstanceid")
    private JobInstanceRecord jobInstance;
    @Column(name = "createtime")
    private Instant createTime;
    @Column(name = "starttime")
    private Instant startTime;
    @Column(name = "endtime")
    private Instant endTime;
    @Column(name = "batchstatus")
    private String batchStatus;
    @Column(name = "exitstatus")
    private String exitStatus;
}
