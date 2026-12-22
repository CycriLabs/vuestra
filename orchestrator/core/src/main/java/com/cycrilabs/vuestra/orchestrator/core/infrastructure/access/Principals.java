package com.cycrilabs.vuestra.orchestrator.core.infrastructure.access;

import java.text.MessageFormat;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.acl.ext.dto.AclEntryDTO;
import com.cycrilabs.vuestra.acl.ext.dto.GrantDTO;
import com.cycrilabs.vuestra.acl.ext.dto.PrincipalDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.acl.ext.entity.PrincipalType;
import com.cycrilabs.vuestra.persons.api.persons.boundary.PersonsService;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonType;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonsRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Resolves the principals in the access of entities from the persons module, which also stores
 * the organizations, as juristic persons.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class Principals {
    /**
     * Organizations before persons, each by name; unknown ones last.
     */
    static final Comparator<PrincipalDTO> ORDER = Comparator
            .comparing((PrincipalDTO principal) -> principal.getType() == PrincipalType.PERSON)
            .thenComparing(PrincipalDTO::getName,
                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
            .thenComparing(PrincipalDTO::getId);

    private final PersonsService personsService;

    /**
     * The access with the names of owner and entries, the entries in the order of their names.
     */
    public AccessDTO resolve(final AccessDTO access) {
        final Map<Principal, PrincipalDTO> known = read(Stream.concat(
                        Stream.ofNullable(access.getOwner()),
                        access.getEntries().stream().map(AclEntryDTO::getPrincipal))
                .map(PrincipalDTO::getId)
                .collect(Collectors.toSet()));
        return resolve(access, known);
    }

    static AccessDTO resolve(final AccessDTO access, final Map<Principal, PrincipalDTO> known) {
        return new AccessDTO(
                access.getOwner() == null ? null : resolve(access.getOwner(), known),
                access.getVisibility(),
                access.getEntries().stream()
                        .map(entry -> new AclEntryDTO(resolve(entry.getPrincipal(), known),
                                entry.getPermission()))
                        .sorted(Comparator.comparing(AclEntryDTO::getPrincipal, ORDER))
                        .toList(),
                access.getMyPermission());
    }

    /**
     * Require that the persons the requested entries add to the current access exist. Entries of
     * persons that no longer exist can stay.
     */
    public void requireAddedPersons(final AccessDTO current, final Collection<GrantDTO> requested)
            throws DataNotFoundException {
        final Set<UUID> added = requested.stream()
                .filter(grant -> grant.getPrincipalType() == PrincipalType.PERSON)
                .map(GrantDTO::getPrincipalId)
                .collect(Collectors.toCollection(HashSet::new));
        current.getEntries().stream()
                .map(AclEntryDTO::getPrincipal)
                .filter(principal -> principal.getType() == PrincipalType.PERSON)
                .map(PrincipalDTO::getId)
                .forEach(added::remove);
        requirePersons(added);
    }

    /**
     * Require that persons with the ids exist; organizations do not count.
     */
    public void requirePersons(final Set<UUID> ids) throws DataNotFoundException {
        final Map<Principal, PrincipalDTO> known = read(ids);
        for (final UUID id : ids) {
            if (!known.containsKey(Principal.person(id))) {
                throw new DataNotFoundException(
                        MessageFormat.format("Person \"{0}\" not found.", id));
            }
        }
    }

    /**
     * The person or organization as principal.
     */
    public static PrincipalDTO toPrincipal(final PersonDTO person) {
        final PrincipalType type = person.getPersonType() == PersonType.JURISTIC
                                   ? PrincipalType.ORGANIZATION
                                   : PrincipalType.PERSON;
        final String name = Stream.of(person.getFirstName(), person.getLastName())
                .filter(part -> part != null && !part.isBlank())
                .collect(Collectors.joining(" "));
        return new PrincipalDTO(type, person.getId(), name, person.getEmail(), false);
    }

    private static PrincipalDTO resolve(final PrincipalDTO principal,
            final Map<Principal, PrincipalDTO> known) {
        final Principal key = new Principal(principal.getType(), principal.getId());
        final PrincipalDTO resolved = known.get(key);
        return resolved == null ? PrincipalDTO.unknown(key) : resolved;
    }

    private Map<Principal, PrincipalDTO> read(final Set<UUID> ids) {
        if (ids.isEmpty()) {
            return Map.of();
        }
        final List<PersonDTO> persons = personsService.read(PersonsRequestDTO.builder()
                .personsIds(ids)
                .top(ids.size())
                .build()).getData();
        return persons.stream()
                .map(Principals::toPrincipal)
                .collect(Collectors.toMap(
                        principal -> new Principal(principal.getType(), principal.getId()),
                        Function.identity()));
    }
}
