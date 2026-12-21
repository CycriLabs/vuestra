package com.cycrilabs.vuestra.mcp.core.projects.control;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.mcp.core.infrastructure.Names;
import com.cycrilabs.vuestra.orchestrator.api.business.query.persons.boundary.PersonsQueryService;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonsRequestDTO;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkiverse.mcp.server.ToolCallException;

/**
 * Resolves the persons the issue tools take as assignee, and names the assignees of issues.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class PersonLookups {
    /**
     * The name of the calling user in tool arguments.
     */
    public static final String ME = "me";
    /**
     * Persons can only be read by ID or page by page, so names are matched within this many.
     */
    private static final int MAX_PERSONS = 1000;

    private final PersonsQueryService personsQueryService;
    private final AuthenticatedUser authenticatedUser;

    /**
     * Finds the person with the given email or name, or the calling user for {@value #ME}.
     *
     * @return the ID of the person
     */
    public String resolve(final String name) {
        if (ME.equalsIgnoreCase(name.strip())) {
            if (authenticatedUser.getPersonId() == null) {
                throw new ToolCallException("The person of the calling user is unknown.");
            }
            return authenticatedUser.getPersonId();
        }
        final List<PersonDTO> persons = personsQueryService.read(
                PersonsRequestDTO.builder().top(MAX_PERSONS).build()).getData();
        return persons.stream()
                .filter(person -> name.strip().equalsIgnoreCase(person.getEmail()))
                .findFirst()
                .orElseGet(() -> Names.resolve("assignee", name, persons, PersonLookups::nameOf))
                .getId()
                .toString();
    }

    /**
     * @return a function naming the person with an ID; it reads each person once and falls back
     *         to the ID for unknown persons
     */
    public Function<String, String> names() {
        final Map<String, String> names = new HashMap<>();
        return id -> id == null || id.isBlank() ? null : names.computeIfAbsent(id, this::read);
    }

    private String read(final String id) {
        try {
            return nameOf(personsQueryService.read(UUID.fromString(id)));
        } catch (final DataNotFoundException | IllegalArgumentException e) {
            return id;
        }
    }

    private static String nameOf(final PersonDTO person) {
        final String name = Stream.of(person.getFirstName(), person.getLastName())
                .filter(part -> part != null && !part.isBlank())
                .collect(Collectors.joining(" "));
        return name.isEmpty() ? person.getEmail() : name;
    }
}
