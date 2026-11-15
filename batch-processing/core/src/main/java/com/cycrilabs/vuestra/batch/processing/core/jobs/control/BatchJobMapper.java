package com.cycrilabs.vuestra.batch.processing.core.jobs.control;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobDTO;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface BatchJobMapper {
    BatchJobDTO toDTO(final BatchJobDefinition definition);
}
