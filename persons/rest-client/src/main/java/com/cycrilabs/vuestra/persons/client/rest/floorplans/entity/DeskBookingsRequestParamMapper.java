package com.cycrilabs.vuestra.persons.client.rest.floorplans.entity;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingsRequestDTO;

/**
 * Maps the query parameters of the own desk bookings ({@link DeskBookingsRequestParamDTO}) to
 * the service level request DTO ({@link DeskBookingsRequestDTO}).
 */
public final class DeskBookingsRequestParamMapper {
    private DeskBookingsRequestParamMapper() {
    }

    /**
     * Maps the paging and filter parameters to a new {@link DeskBookingsRequestDTO}.
     *
     * @param requestParams the query parameters of the request
     * @return the mapped desk bookings request
     */
    public static DeskBookingsRequestDTO toDeskBookingsRequest(
            final DeskBookingsRequestParamDTO requestParams) {
        if (requestParams == null) {
            return DeskBookingsRequestDTO.builder().build();
        }
        return ListRequestParamMapper.apply(DeskBookingsRequestDTO.builder(), requestParams)
                .from(requestParams.getFrom())
                .to(requestParams.getTo())
                .status(requestParams.getStatus())
                .organizations(requestParams.getOrganizations())
                .floorPlans(requestParams.getFloorPlans())
                .desks(requestParams.getDesks())
                .persons(requestParams.getPersons())
                .slots(requestParams.getSlots())
                .types(requestParams.getTypes())
                .search(requestParams.getSearch())
                .build();
    }
}
