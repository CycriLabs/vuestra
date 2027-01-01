package com.cycrilabs.vuestra.persons.core.dashboards.control;

import java.util.Map;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.Named;

import com.cycrilabs.vuestra.persons.api.dashboards.entity.CreateWidgetDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.UpdateWidgetDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.WidgetDTO;
import com.cycrilabs.vuestra.persons.core.dashboards.entity.Widget;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface WidgetMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "dashboard" })
    WidgetDTO toDTO(final Widget entity);

    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "creator", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "dashboard", ignore = true),
            @Mapping(target = "config", qualifiedByName = "normalizeConfig")
    })
    Widget fromDTO(final CreateWidgetDTO dto);

    @BeanMapping(ignoreUnmappedSourceProperties = { "id" })
    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "creator", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "dashboard", ignore = true),
            @Mapping(target = "config", qualifiedByName = "normalizeConfig")
    })
    Widget fromDTO(final UpdateWidgetDTO dto);

    @BeanMapping(ignoreUnmappedSourceProperties = { "id" })
    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "creator", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "dashboard", ignore = true),
            @Mapping(target = "config", qualifiedByName = "normalizeConfig")
    })
    void patchDTO(final UpdateWidgetDTO dto, @MappingTarget final Widget entity);

    @Named("normalizeConfig")
    default Map<String, Object> normalizeConfig(final Map<String, Object> config) {
        return WidgetConfigs.normalize(config);
    }
}
