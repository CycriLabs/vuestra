package com.cycrilabs.vuestra.persons.api.persons.entity;

import java.util.Set;
import java.util.UUID;

import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class PersonsRequestDTO extends PageRequestDTO {
    @QueryParam("id")
    private Set<UUID> personsIds;
    /**
     * Only persons whose first name, last name or full name contains the text, ignoring case.
     */
    private String search;
    /**
     * Only persons of this type. If {@code null}, persons of all types are returned.
     */
    private PersonType personType;
}
