package com.cycrilabs.vuestra.timelogs.core.logs.control;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

import com.cycrilabs.vuestra.timelogs.api.logs.entity.CreateTimeLogDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.UpdateTimeLogDTO;
import com.cycrilabs.vuestra.timelogs.core.logs.entity.TimeLog;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface TimeLogMapper {
    TimeLogDTO toDTO(final TimeLog entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "created", ignore = true)
    @Mapping(target = "updated", ignore = true)
    TimeLog fromDTO(final CreateTimeLogDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "creator", ignore = true)
    @Mapping(target = "created", ignore = true)
    @Mapping(target = "updated", ignore = true)
    @Mapping(target = "userId", ignore = true)
    void patchDTO(final UpdateTimeLogDTO dto, @MappingTarget final TimeLog entity);
}
