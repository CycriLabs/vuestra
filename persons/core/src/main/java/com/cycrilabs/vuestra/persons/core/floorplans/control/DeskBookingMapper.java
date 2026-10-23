package com.cycrilabs.vuestra.persons.core.floorplans.control;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBooking;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface DeskBookingMapper {
    @Mapping(target = "deskId", source = "desk.id")
    @Mapping(target = "personId", source = "person.id")
    @Mapping(target = "date", source = "bookingDate")
    DeskBookingDTO toDTO(DeskBooking entity);
}
