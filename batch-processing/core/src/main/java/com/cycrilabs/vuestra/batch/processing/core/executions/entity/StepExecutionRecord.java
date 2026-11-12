package com.cycrilabs.vuestra.batch.processing.core.executions.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.Immutable;

import lombok.Getter;

/**
 * Read-only view of a step execution in JBeret's job repository; JBeret writes it.
 */
@Getter
@Entity
@Immutable
@Table(name = "step_execution")
public class StepExecutionRecord {
    @Id
    @Column(name = "stepexecutionid")
    private Long id;
    @Column(name = "jobexecutionid")
    private Long jobExecutionId;
    @Column(name = "stepname")
    private String stepName;
    @Column(name = "starttime")
    private Instant startTime;
    @Column(name = "endtime")
    private Instant endTime;
    @Column(name = "batchstatus")
    private String batchStatus;
    @Column(name = "exitstatus")
    private String exitStatus;
    @Column(name = "executionexception")
    private String executionException;
    @Column(name = "persistentuserdata")
    private byte[] persistentUserData;
    @Column(name = "readcount")
    private Integer readCount;
    @Column(name = "writecount")
    private Integer writeCount;
    @Column(name = "commitcount")
    private Integer commitCount;
    @Column(name = "rollbackcount")
    private Integer rollbackCount;
    @Column(name = "readskipcount")
    private Integer readSkipCount;
    @Column(name = "processskipcount")
    private Integer processSkipCount;
    @Column(name = "filtercount")
    private Integer filterCount;
    @Column(name = "writeskipcount")
    private Integer writeSkipCount;
}
