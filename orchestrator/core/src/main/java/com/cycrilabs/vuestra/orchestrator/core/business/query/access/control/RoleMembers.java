package com.cycrilabs.vuestra.orchestrator.core.business.query.access.control;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.access.api.roles.entity.RoleAssignmentDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.access.entity.RoleMemberDTO;
import com.cycrilabs.vuestra.persons.api.persons.boundary.PersonsService;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonsRequestDTO;

/**
 * Turns role assignments into members with the name and email of their person.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class RoleMembers {
    private final PersonsService personsService;

    public List<RoleMemberDTO> toMembers(final Collection<RoleAssignmentDTO> assignments) {
        final Map<UUID, PersonDTO> persons = readPersons(assignments.stream()
                .map(RoleAssignmentDTO::getPersonId)
                .collect(Collectors.toSet()));
        return assignments.stream()
                .map(assignment -> toMember(assignment, persons.get(assignment.getPersonId())))
                .toList();
    }

    public static RoleMemberDTO toMember(final RoleAssignmentDTO assignment,
            final PersonDTO person) {
        final RoleMemberDTO member = new RoleMemberDTO();
        member.setPersonId(assignment.getPersonId());
        member.setAssignedBy(assignment.getCreator());
        member.setAssigned(assignment.getCreated());
        if (person != null) {
            member.setFirstName(person.getFirstName());
            member.setLastName(person.getLastName());
            member.setEmail(person.getEmail());
        }
        return member;
    }

    private Map<UUID, PersonDTO> readPersons(final Set<UUID> ids) {
        if (ids.isEmpty()) {
            return Map.of();
        }
        final PersonsRequestDTO request = PersonsRequestDTO.builder()
                .personsIds(ids)
                .top(ids.size())
                .build();
        return personsService.read(request).getData().stream()
                .collect(Collectors.toMap(PersonDTO::getId, Function.identity()));
    }
}
