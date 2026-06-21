package com.cycrilabs.vuestra.batch.processing.api.jobs.entity;

import java.util.Date;
import java.util.Properties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class JobExecutionDTO {
    private long executionId;
    private String href;
    private Date createTime;
    private Date lastUpdatedTime;
    private Properties jobParameters;
    private String jobName;
    private long jobInstanceId;
}
