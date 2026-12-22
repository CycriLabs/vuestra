package com.cycrilabs.vuestra.orchestrator.core.business.query.access.control;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;

import com.cycrilabs.vuestra.acl.ext.dto.PrincipalDTO;
import com.cycrilabs.vuestra.acl.ext.entity.PrincipalType;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.access.Principals;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonType;

/**
 * Combines the principals a user can share entities with.
 */
public final class PrincipalSearch {
    private PrincipalSearch() {
    }

    /**
     * The organizations whose name contains the search, then the colleagues, then the person
     * with the searched email unless it is one of the colleagues. An organization found by email
     * is left out, as organizations are only offered to their employees.
     */
    public static List<PrincipalDTO> combine(final String search,
            final Collection<OrganizationDTO> organizations,
            final Collection<PersonDTO> colleagues, final Optional<PersonDTO> byEmail) {
        final String part = search == null ? "" : search.strip().toLowerCase(Locale.ROOT);
        final Stream<PrincipalDTO> matching = organizations.stream()
                .filter(organization -> organization.getName().toLowerCase(Locale.ROOT)
                        .contains(part))
                .map(organization -> new PrincipalDTO(PrincipalType.ORGANIZATION,
                        organization.getId(), organization.getName(), organization.getEmail(),
                        false));
        final Stream<PrincipalDTO> stranger = byEmail.stream()
                .filter(person -> person.getPersonType() == PersonType.NATURAL)
                .filter(person -> colleagues.stream()
                        .noneMatch(colleague -> colleague.getId().equals(person.getId())))
                .map(Principals::toPrincipal);
        return Stream.of(matching, colleagues.stream().map(Principals::toPrincipal), stranger)
                .flatMap(principals -> principals)
                .toList();
    }
}
