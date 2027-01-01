package com.cycrilabs.vuestra.orchestrator.core.business.query.persons.control;

import java.text.MessageFormat;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.persons.entity.PersonSummaryDTO;
import com.cycrilabs.vuestra.persons.api.persons.boundary.PersonsService;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonType;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonsRequestDTO;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Reads natural persons as the current person sees them: everybody with their name, colleagues
 * also with their email.
 */
@RequiredArgsConstructor
@RequestScoped
public class PersonSummaries {
    static final Set<String> SORT_FIELDS = Set.of("firstName", "lastName");

    private final PersonsService personsService;
    private final AuthenticatedUser authenticatedUser;

    public PersonSummaryDTO read(final UUID id) throws DataNotFoundException {
        final PersonDTO person = personsService.read(id);
        if (person.getPersonType() != PersonType.NATURAL) {
            throw new DataNotFoundException(
                    MessageFormat.format("No person with given ID \"{0}\" found", id));
        }
        return toSummaries(List.of(person)).getFirst();
    }

    /**
     * @throws BadRequestException
     *         if the request sorts by another field than the names
     */
    public ListDTO<PersonSummaryDTO> read(final PersonsRequestDTO request) {
        validateSort(request.getSort());
        request.setPersonType(PersonType.NATURAL);
        final ListDTO<PersonDTO> persons = personsService.read(request);
        return new ListDTO<>(toSummaries(persons.getData()), persons.getMeta().getTotalCount());
    }

    /**
     * The given persons, empty without IDs.
     *
     * @throws BadRequestException
     *         if the page sorts by another field than the names
     */
    public ListDTO<PersonSummaryDTO> read(final Set<UUID> ids, final PageRequestDTO page) {
        validateSort(page.getSort());
        if (ids.isEmpty()) {
            // a request without IDs would not be limited to any
            return new ListDTO<>(List.of(), Long.valueOf(0));
        }
        return read(PersonsRequestDTO.builder()
                .personsIds(ids)
                .top(page.getTop())
                .skip(page.getSkip())
                .sort(page.getSort())
                .build());
    }

    private List<PersonSummaryDTO> toSummaries(final List<PersonDTO> persons) {
        final Set<UUID> colleagueIds = personsService.readColleagueIds(
                persons.stream().map(PersonDTO::getId).collect(Collectors.toSet()));
        return persons.stream()
                .map(person -> toSummary(person, authenticatedUser.getPersonId(), colleagueIds))
                .toList();
    }

    static PersonSummaryDTO toSummary(final PersonDTO person, final String currentPersonId,
            final Set<UUID> colleagueIds) {
        final boolean showsEmail = person.getId().toString().equals(currentPersonId)
                || colleagueIds.contains(person.getId());
        return new PersonSummaryDTO(person.getId(), person.getFirstName(), person.getLastName(),
                showsEmail ? person.getEmail() : null);
    }

    static void validateSort(final List<SortRequestDTO> sort) {
        if (sort == null) {
            return;
        }
        for (final SortRequestDTO entry : sort) {
            if (entry.getField() == null || !SORT_FIELDS.contains(entry.getField())) {
                throw new BadRequestException(MessageFormat.format(
                        "Persons cannot be sorted by \"{0}\"; supported fields are firstName and "
                                + "lastName.", entry.getField()));
            }
        }
    }
}
