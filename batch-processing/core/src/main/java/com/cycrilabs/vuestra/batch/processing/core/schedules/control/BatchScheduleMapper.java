package com.cycrilabs.vuestra.batch.processing.core.schedules.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchScheduleDTO;
import com.cycrilabs.vuestra.batch.processing.core.schedules.entity.BatchSchedule;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface BatchScheduleMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = "creator")
    @Mapping(target = "jobDisplayName", ignore = true)
    @Mapping(target = "nextExecutionAt", ignore = true)
    @Mapping(target = "lastExecution", ignore = true)
    BatchScheduleDTO toDTO(final BatchSchedule entity);
}
