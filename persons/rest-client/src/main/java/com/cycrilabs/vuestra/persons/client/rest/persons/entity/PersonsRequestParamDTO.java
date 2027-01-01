package com.cycrilabs.vuestra.persons.client.rest.persons.entity;

import java.util.Set;
import java.util.UUID;

import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class PersonsRequestParamDTO extends ListRequestParamDTO {
    @QueryParam("id")
    private Set<UUID> personsIds;
    /**
     * Case-insensitive search in the name of the persons: first name, last name or both.
     */
    @QueryParam("search")
    private String search;
}
