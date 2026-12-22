package com.cycrilabs.vuestra.orchestrator.core.business.query.access.boundary;

import java.util.List;
import java.util.Optional;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.dto.PrincipalDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.access.boundary.PrincipalsQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.access.control.PrincipalSearch;
import com.cycrilabs.vuestra.persons.api.organizations.boundary.OrganizationsService;
import com.cycrilabs.vuestra.persons.api.persons.boundary.PersonsService;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonStatus;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class PrincipalsQueryServiceImpl implements PrincipalsQueryService {
    private static final int MAX_COLLEAGUES = 20;

    private final OrganizationsService organizationsService;
    private final PersonsService personsService;

    @Override
    public ListDTO<PrincipalDTO> search(final String search) {
        final List<PrincipalDTO> principals = PrincipalSearch.combine(search,
                organizationsService.readMine(PersonStatus.ACTIVE).getData(),
                personsService.readColleagues(search, MAX_COLLEAGUES),
                findByEmail(search));
        return new ListDTO<>(principals, (long) principals.size());
    }

    private Optional<PersonDTO> findByEmail(final String search) {
        if (search == null || !search.contains("@")) {
            return Optional.empty();
        }
        try {
            return Optional.of(personsService.readByEmail(search.strip()));
        } catch (final DataNotFoundException e) {
            return Optional.empty();
        }
    }
}
