package com.cycrilabs.vuestra.persons.core.dashboards.control;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Mappings;

import com.cycrilabs.vuestra.persons.api.dashboards.entity.CreateDashboardDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.DashboardDTO;
import com.cycrilabs.vuestra.persons.core.dashboards.entity.Dashboard;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI, uses = { WidgetMapper.class })
public interface DashboardMapper {
    DashboardDTO toDTO(final Dashboard entity);

    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
    })
    Dashboard fromDTO(final CreateDashboardDTO dto);
}
