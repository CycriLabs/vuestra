package com.cycrilabs.vuestra.persons.core.floorplans.control;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.BookingPersonDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBooking;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface DeskBookingMapper {
    @Mapping(target = "organizationId", source = "desk.floorPlan.organization.id")
    @Mapping(target = "organizationName", source = "desk.floorPlan.organization.firstName")
    @Mapping(target = "floorPlanId", source = "desk.floorPlan.id")
    @Mapping(target = "floorPlanName", source = "desk.floorPlan.name")
    @Mapping(target = "floorId", source = "desk.floorId")
    @Mapping(target = "deskId", source = "desk.id")
    @Mapping(target = "deskNumber", source = "desk.deskNumber")
    @Mapping(target = "deskType", source = "desk.type")
    @Mapping(target = "date", source = "bookingDate")
    @Mapping(target = "seriesId", source = "series.id")
    @Mapping(target = "attending", ignore = true)
    @BeanMapping(ignoreUnmappedSourceProperties = "remindedAt")
    DeskBookingDTO toDTO(DeskBooking entity);

    /**
     * The attendees ordered by name.
     */
    default List<BookingPersonDTO> attendees(final Set<Person> attendees) {
        if (attendees == null) {
            return List.of();
        }
        return attendees.stream()
                .sorted(Comparator.comparing((Person person) -> Objects.toString(
                                person.getLastName(), ""), String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(person -> Objects.toString(person.getFirstName(), ""),
                                String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Person::getId))
                .map(this::toPersonDTO)
                .toList();
    }

    default BookingPersonDTO toPersonDTO(final Person person) {
        if (person == null) {
            return null;
        }
        return new BookingPersonDTO(person.getId(), person.getFirstName(), person.getLastName());
    }
}
