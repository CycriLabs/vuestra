package com.cycrilabs.vuestra.persons.api.persons.boundary;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.cycrilabs.vuestra.persons.api.persons.entity.ConnectLoginDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.CreatePersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonsRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

public interface PersonsService {
    /**
     * Create a natural person, e.g. to prepare it before its first login.
     *
     * @throws com.cycrilabs.vuestra.persons.api.persons.entity.InvalidPersonException
     *         if the person is not a natural person
     * @throws DuplicateEntityKeyException
     *         if the email is already used
     */
    PersonDTO create(CreatePersonDTO dto) throws DuplicateEntityKeyException;

    /**
     * The persons matching the request, ordered by last and first name unless it sorts otherwise.
     */
    ListDTO<PersonDTO> read(PersonsRequestDTO request);

    PersonDTO read(UUID id) throws DataNotFoundException;

    /**
     * The natural person with the given email, ignoring case. The email of an organization is only
     * a contact address, so organizations are not found.
     */
    PersonDTO readByEmail(String email) throws DataNotFoundException;

    /**
     * The colleagues of the current person: everyone else whose employment by one of the person's
     * organizations has not ended, ordered by name. Empty if no person is connected to the login.
     *
     * @param search
     *         case-insensitive search in first name, last name and email; {@code null} or blank
     *         for all colleagues
     * @param limit
     *         maximum number of colleagues to return
     */
    List<PersonDTO> readColleagues(String search, int limit);

    /**
     * Those of the given persons who are colleagues of the current person, by the same rule as
     * {@link #readColleagues(String, int)}.
     */
    Set<UUID> readColleagueIds(Set<UUID> personIds);

    /**
     * Resolve the person of a login by its email, ignoring case. A natural person with that email,
     * e.g. one added as employee before, is reused; otherwise a natural person is created from the
     * login. The first time a person is resolved this way, the time is recorded as
     * {@link com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO#getLoginConnectedAt()}.
     *
     * @throws DuplicateEntityKeyException
     *         if a concurrent request created the person meanwhile; a retry resolves the created
     *         person
     */
    PersonDTO connectLogin(ConnectLoginDTO login) throws DuplicateEntityKeyException;
}
