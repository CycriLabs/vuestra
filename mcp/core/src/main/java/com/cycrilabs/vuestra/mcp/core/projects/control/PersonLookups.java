package com.cycrilabs.vuestra.mcp.core.projects.control;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.dto.PrincipalDTO;
import com.cycrilabs.vuestra.acl.ext.entity.PrincipalType;
import com.cycrilabs.vuestra.mcp.core.infrastructure.Names;
import com.cycrilabs.vuestra.orchestrator.api.business.query.access.boundary.PrincipalsQueryService;
import com.cycrilabs.vuestra.orchestrator.api.business.query.persons.boundary.PersonsQueryService;
import com.cycrilabs.vuestra.orchestrator.api.business.query.persons.entity.PersonSummaryDTO;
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
     * Maximum number of persons read whose name contains the searched one.
     */
    private static final int MAX_PERSONS = 1000;

    private final PersonsQueryService personsQueryService;
    private final PrincipalsQueryService principalsQueryService;
    private final AuthenticatedUser authenticatedUser;

    /**
     * Finds the person with the given email or name, or the calling user for {@value #ME}. An email
     * has to match completely.
     *
     * @return the ID of the person
     */
    public String resolve(final String name) {
        final String wanted = name.strip();
        if (ME.equalsIgnoreCase(wanted)) {
            if (authenticatedUser.getPersonId() == null) {
                throw new ToolCallException("The person of the calling user is unknown.");
            }
            return authenticatedUser.getPersonId();
        }
        return findByEmail(wanted).orElseGet(() -> findByName(wanted)).toString();
    }

    private Optional<UUID> findByEmail(final String email) {
        if (!email.contains("@")) {
            return Optional.empty();
        }
        return principalsQueryService.search(email).getData().stream()
                .filter(principal -> principal.getType() == PrincipalType.PERSON)
                .filter(principal -> email.equalsIgnoreCase(principal.getEmail()))
                .map(PrincipalDTO::getId)
                .findFirst();
    }

    private UUID findByName(final String name) {
        final List<PersonSummaryDTO> persons = personsQueryService.read(
                PersonsRequestDTO.builder().search(name).top(MAX_PERSONS).build()).getData();
        if (persons.isEmpty()) {
            throw new ToolCallException(String.format(
                    "Unknown assignee '%s'. Pass the name or the complete email of a person.",
                    name));
        }
        return Names.resolve("assignee", name, persons, PersonLookups::nameOf).id();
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

    private static String nameOf(final PersonSummaryDTO person) {
        final String name = Stream.of(person.firstName(), person.lastName())
                .filter(part -> part != null && !part.isBlank())
                .collect(Collectors.joining(" "));
        return name.isEmpty() ? person.id().toString() : name;
    }
}
