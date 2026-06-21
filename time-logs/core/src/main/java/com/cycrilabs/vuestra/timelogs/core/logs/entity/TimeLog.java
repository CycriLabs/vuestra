package com.cycrilabs.vuestra.timelogs.core.logs.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.cycrilabs.vuestra.jpa.ext.entity.BusinessRelationEntity;

/**
 * Entity representing a time log entry.
 */
@Getter
@Setter
@Entity
public class TimeLog extends BusinessRelationEntity {
    @NotBlank
    private String userId;
    @NotNull
    private String businessModule;
    @NotNull
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    @JdbcTypeCode(SqlTypes.LONGNVARCHAR)
    private String description;
}
