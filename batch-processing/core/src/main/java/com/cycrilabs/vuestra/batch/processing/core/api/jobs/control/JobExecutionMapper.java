package com.cycrilabs.vuestra.batch.processing.core.api.jobs.control;

import jakarta.batch.runtime.JobExecution;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Mappings;

import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.JobExecutionDTO;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface JobExecutionMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "batchStatus", "startTime", "endTime",
            "exitStatus" })
    @Mappings(value = {
            @Mapping(target = "href", ignore = true),
            @Mapping(target = "jobInstanceId", ignore = true),
    })
    JobExecutionDTO toDTO(final JobExecution entity);
}
