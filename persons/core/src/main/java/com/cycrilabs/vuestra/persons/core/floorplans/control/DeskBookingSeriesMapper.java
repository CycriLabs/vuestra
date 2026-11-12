package com.cycrilabs.vuestra.persons.core.floorplans.control;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSeriesDTO;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBooking;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBookingSeries;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI,
        uses = { DeskBookingMapper.class, FloorPlanMapper.class })
public interface DeskBookingSeriesMapper {
    /**
     * The series with the given bookings of it.
     */
    @Mapping(target = "organizationId", source = "series.desk.floorPlan.organization.id")
    @Mapping(target = "floorPlanId", source = "series.desk.floorPlan.id")
    @Mapping(target = "floorPlanName", source = "series.desk.floorPlan.name")
    @Mapping(target = "deskId", source = "series.desk.id")
    @Mapping(target = "deskNumber", source = "series.desk.deskNumber")
    @Mapping(target = "deskType", source = "series.desk.type")
    @Mapping(target = "skipped", ignore = true)
    DeskBookingSeriesDTO toDTO(DeskBookingSeries series, List<DeskBooking> occurrences);
}
