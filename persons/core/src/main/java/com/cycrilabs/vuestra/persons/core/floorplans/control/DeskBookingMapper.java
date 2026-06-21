package com.cycrilabs.vuestra.persons.core.floorplans.control;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Mappings;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateDeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBooking;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI,
        unmappedSourcePolicy = org.mapstruct.ReportingPolicy.IGNORE)
public interface DeskBookingMapper {
    @Mappings(value = {
            @Mapping(target = "deskId", source = "desk.id"),
    })
    DeskBookingDTO toDTO(final DeskBooking entity);

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "creator", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "desk", ignore = true)
    })
    DeskBooking fromDTO(final CreateDeskBookingDTO dto);
}
