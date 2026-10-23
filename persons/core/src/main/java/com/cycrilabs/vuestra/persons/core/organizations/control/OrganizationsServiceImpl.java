package com.cycrilabs.vuestra.persons.core.organizations.control;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.persons.api.organizations.boundary.OrganizationsService;
import com.cycrilabs.vuestra.persons.api.organizations.entity.CreateOrganizationDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.InvalidEmploymentException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.InvalidOrganizationException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationAccessDeniedException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationRole;
import com.cycrilabs.vuestra.persons.api.organizations.entity.UpdateOrganizationDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.AddressDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonStatus;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonType;
import com.cycrilabs.vuestra.persons.core.organizations.boundary.EmploymentsRepository;
import com.cycrilabs.vuestra.persons.core.organizations.entity.Employment;
import com.cycrilabs.vuestra.persons.core.persons.boundary.PersonsRepository;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

/**
 * In validate only mode, the rules are checked but nothing is written. Domain exceptions do not
 * roll back the transaction, so that a process may report them after a validating run.
 */
@RequiredArgsConstructor
@RequestScoped
@Transactional(dontRollbackOn = { OrganizationAccessDeniedException.class,
        InvalidOrganizationException.class, InvalidEmploymentException.class })
public class OrganizationsServiceImpl implements OrganizationsService {
    private final OrganizationAccess organizationAccess;
    private final OrganizationMapper mapper;
    private final PersonsRepository personsRepository;
    private final EmploymentsRepository employmentsRepository;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    public OrganizationDTO create(final CreateOrganizationDTO dto)
            throws DataNotFoundException, DuplicateEntityKeyException {
        final Person owner =
                personsRepository.readById(organizationAccess.requireCurrentPersonId());

        final Person organization = new Person();
        organization.setPersonType(PersonType.JURISTIC);
        applyDTO(organization, dto.getName(), dto.getEmail(), dto.getAddress());
        requireUniqueEmail(organization);

        final Employment employment = new Employment();
        employment.setOrganization(organization);
        employment.setPerson(owner);
        employment.setRole(OrganizationRole.OWNER);
        EmploymentValidator.validate(employment);

        personsRepository.persist(organization);
        employmentsRepository.persist(employment);
        return mapper.toDTO(organization, OrganizationRole.OWNER, 1);
    }

    @Override
    public ListDTO<OrganizationDTO> readMine(final PersonStatus status) {
        final List<Employment> employments = organizationAccess.currentPersonId()
                .map(personId -> employmentsRepository.findActiveByPerson(personId, status,
                        LocalDate.now()))
                .orElse(List.of());
        final Map<UUID, Long> employeeCounts = employmentsRepository.countActiveByOrganizations(
                employments.stream().map(employment -> employment.getOrganization().getId())
                        .toList(), LocalDate.now());

        final List<OrganizationDTO> data = employments.stream()
                .map(employment -> mapper.toDTO(employment.getOrganization(),
                        employment.getRole(),
                        employeeCounts.getOrDefault(employment.getOrganization().getId(), 0L)))
                .toList();
        return new ListDTO<>(data, Long.valueOf(data.size()));
    }

    @Override
    public OrganizationDTO read(final UUID id) throws DataNotFoundException {
        return toDTO(organizationAccess.requireMember(id));
    }

    @Override
    public OrganizationDTO update(final UUID id, final UpdateOrganizationDTO dto)
            throws DataNotFoundException, DuplicateEntityKeyException {
        final Employment employment = organizationAccess.requireAdmin(id);
        final Person organization = employment.getOrganization();
        requireActive(organization);
        requireUniqueEmail(id, normalizeEmail(dto.getEmail()));
        if (requestExecutionContext.isValidateOnly()) {
            return toDTO(employment);
        }

        applyDTO(organization, dto.getName(), dto.getEmail(), dto.getAddress());
        personsRepository.update(organization);
        return toDTO(employment);
    }

    @Override
    public OrganizationDTO archive(final UUID id) throws DataNotFoundException {
        return changeStatus(id, PersonStatus.ARCHIVED);
    }

    @Override
    public OrganizationDTO restore(final UUID id) throws DataNotFoundException {
        return changeStatus(id, PersonStatus.ACTIVE);
    }

    /**
     * Reject changes of an archived organization.
     */
    public static void requireActive(@NotNull final Person organization) {
        if (organization.getStatus() == PersonStatus.ARCHIVED) {
            throw new InvalidOrganizationException(MessageFormat.format(
                    "Organization \"{0}\" is archived and cannot be changed.",
                    organization.getId()));
        }
    }

    private OrganizationDTO changeStatus(final UUID id, final PersonStatus status)
            throws DataNotFoundException {
        final Employment employment = organizationAccess.requireOwner(id);
        if (!requestExecutionContext.isValidateOnly()) {
            employment.getOrganization().setStatus(status);
        }
        return toDTO(employment);
    }

    private void applyDTO(final Person organization, final String name, final String email,
            final AddressDTO address) {
        organization.setFirstName(name);
        organization.setEmail(normalizeEmail(email));
        if (address == null) {
            organization.setAddress(null);
        } else if (organization.getAddress() == null) {
            organization.setAddress(mapper.fromDTO(address));
        } else {
            mapper.updateFromDTO(address, organization.getAddress());
        }
    }

    private static String normalizeEmail(final String email) {
        return email == null || email.isBlank() ? null : email.strip();
    }

    private void requireUniqueEmail(final Person organization) throws DuplicateEntityKeyException {
        requireUniqueEmail(organization.getId(), organization.getEmail());
    }

    /**
     * Reject an email of another person before anything is written, so that the duplicate is also
     * reported in validate only mode.
     */
    private void requireUniqueEmail(final UUID organizationId, final String email)
            throws DuplicateEntityKeyException {
        if (email == null) {
            return;
        }
        try {
            final Person person = personsRepository.readByEmail(email);
            if (!person.getId().equals(organizationId)) {
                throw new DuplicateEntityKeyException(
                        MessageFormat.format("Person with email \"{0}\" already exists.", email));
            }
        } catch (final DataNotFoundException e) {
            // the email is not used yet
        }
    }

    private OrganizationDTO toDTO(final Employment employment) {
        final UUID organizationId = employment.getOrganization().getId();
        final long employeeCount = employmentsRepository
                .countActiveByOrganizations(List.of(organizationId), LocalDate.now())
                .getOrDefault(organizationId, 0L);
        return mapper.toDTO(employment.getOrganization(), employment.getRole(), employeeCount);
    }
}
