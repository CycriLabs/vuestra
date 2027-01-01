package com.cycrilabs.vuestra.persons.core.persons.control;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.persons.api.persons.boundary.PersonsService;
import com.cycrilabs.vuestra.persons.api.persons.entity.ConnectLoginDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.CreatePersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.InvalidPersonException;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonType;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonsRequestDTO;
import com.cycrilabs.vuestra.persons.core.organizations.boundary.EmploymentsRepository;
import com.cycrilabs.vuestra.persons.core.organizations.control.OrganizationAccess;
import com.cycrilabs.vuestra.persons.core.persons.boundary.PersonsRepository;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

/**
 * Domain exceptions do not roll back the transaction, so that a process may report them after a
 * validating run.
 */
@RequiredArgsConstructor
@RequestScoped
@Transactional(dontRollbackOn = InvalidPersonException.class)
public class PersonsServiceImpl implements PersonsService {
    private final PersonMapper mapper;
    private final PersonsRepository repository;
    private final EmploymentsRepository employmentsRepository;
    private final OrganizationAccess organizationAccess;

    @Override
    public PersonDTO create(final CreatePersonDTO dto) throws DuplicateEntityKeyException {
        PersonValidator.validateCreate(dto);
        try {
            final Person person = repository.readByEmail(dto.getEmail());
            if (person != null) {
                throw new DuplicateEntityKeyException(
                        "Person with email \"" + dto.getEmail() + "\" already exists.");
            }
        } catch (final DataNotFoundException e) {
            // do nothing, this is expected if the person does not exist
        }

        final Person entity = mapper.fromDTO(dto);
        repository.persist(entity);
        return mapper.toDTO(entity);
    }

    @Override
    public ListDTO<PersonDTO> read(final PersonsRequestDTO requestParams) {
        final List<PersonDTO> data = repository.findByFilter(requestParams)
                .stream()
                .map(mapper::toDTO)
                .toList();
        final Long dataCount = repository.countByFilter(requestParams);
        return new ListDTO<>(data, dataCount);
    }

    @Override
    public PersonDTO read(final UUID id) throws DataNotFoundException {
        final Person person = repository.readById(id);
        return mapper.toDTO(person);
    }

    @Override
    public PersonDTO readByEmail(final String email) throws DataNotFoundException {
        final Person person = repository.readByEmail(email);
        return mapper.toDTO(person);
    }

    @Override
    public List<PersonDTO> readColleagues(final String search, final int limit) {
        return organizationAccess.currentPersonId()
                .map(personId -> employmentsRepository.findColleagues(personId, search,
                                LocalDate.now(), limit).stream()
                        .map(mapper::toDTO)
                        .toList())
                .orElse(List.of());
    }

    @Override
    public Set<UUID> readColleagueIds(final Set<UUID> personIds) {
        return organizationAccess.currentPersonId()
                .map(personId -> employmentsRepository.findColleagueIds(personId, personIds,
                        LocalDate.now()))
                .orElse(Set.of());
    }

    @Override
    public PersonDTO connectLogin(final ConnectLoginDTO login) throws DuplicateEntityKeyException {
        Person person;
        try {
            person = repository.readByEmail(login.getEmail());
            if (person.getPersonType() != PersonType.NATURAL) {
                throw new DuplicateEntityKeyException("Email \"" + login.getEmail()
                        + "\" belongs to an organization and cannot be used for a login.");
            }
        } catch (final DataNotFoundException e) {
            person = new Person();
            person.setPersonType(PersonType.NATURAL);
            person.setFirstName(login.getFirstName());
            person.setLastName(login.getLastName());
            person.setEmail(login.getEmail());
            person.setCreator(login.getEmail());
            repository.persistNow(person);
        }

        if (person.getLoginConnectedAt() == null) {
            person.setLoginConnectedAt(Instant.now());
        }
        return mapper.toDTO(person);
    }
}
