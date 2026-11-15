package com.cycrilabs.vuestra.batch.processing.core.jobs.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobDTO;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobParameterDTO;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobParameterDefinition;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface BatchJobMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = "defaultSchedule")
    @Mapping(target = "lastExecution", ignore = true)
    @Mapping(target = "scheduleCount", ignore = true)
    @Mapping(target = "enabledScheduleCount", ignore = true)
    @Mapping(target = "nextExecutionAt", ignore = true)
    BatchJobDTO toDTO(final BatchJobDefinition definition);

    BatchJobParameterDTO toDTO(final BatchJobParameterDefinition definition);
}
