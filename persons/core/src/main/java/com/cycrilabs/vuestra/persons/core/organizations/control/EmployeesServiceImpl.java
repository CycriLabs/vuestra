package com.cycrilabs.vuestra.persons.core.organizations.control;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.persons.api.organizations.boundary.EmployeesService;
import com.cycrilabs.vuestra.persons.api.organizations.entity.AddEmployeeDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.EmployeeDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.EmployeesRequestDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.InvalidEmploymentException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.InvalidOrganizationException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationAccessDeniedException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationRole;
import com.cycrilabs.vuestra.persons.api.organizations.entity.TeamRefDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.UpdateEmploymentDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonType;
import com.cycrilabs.vuestra.persons.core.organizations.boundary.EmploymentsRepository;
import com.cycrilabs.vuestra.persons.core.organizations.boundary.TeamsRepository;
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
public class EmployeesServiceImpl implements EmployeesService {
    private final OrganizationAccess organizationAccess;
    private final EmployeeMapper mapper;
    private final PersonsRepository personsRepository;
    private final EmploymentsRepository employmentsRepository;
    private final TeamsRepository teamsRepository;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    public ListDTO<EmployeeDTO> list(final UUID organizationId, final EmployeesRequestDTO request)
            throws DataNotFoundException {
        organizationAccess.requireMember(organizationId);
        final LocalDate today = LocalDate.now();
        final List<Employment> employments =
                employmentsRepository.findByOrganization(organizationId, request, today);
        final Map<UUID, List<TeamRefDTO>> teams = teamsRepository.findRefsByEmployments(
                employments.stream().map(Employment::getId).toList());
        final List<EmployeeDTO> data = employments.stream()
                .map(employment -> {
                    final EmployeeDTO dto = mapper.toDTO(employment);
                    dto.setTeams(teams.getOrDefault(employment.getId(), List.of()));
                    return dto;
                })
                .toList();
        return new ListDTO<>(data,
                employmentsRepository.countByOrganization(organizationId, request, today));
    }

    @Override
    public EmployeeDTO add(final UUID organizationId, final AddEmployeeDTO dto)
            throws DataNotFoundException, DuplicateEntityKeyException {
        final Employment current = organizationAccess.requireAdmin(organizationId);
        final Person organization = current.getOrganization();
        OrganizationsServiceImpl.requireActive(organization);
        final OrganizationRole role = dto.getRole() == null ? OrganizationRole.EMPLOYEE
                                                            : dto.getRole();
        if (role == OrganizationRole.OWNER) {
            requireOwner(current);
        }

        final Employment employment = new Employment();
        employment.setOrganization(organization);
        employment.setPerson(resolvePerson(dto));
        employment.setRole(role);
        employment.setJobTitle(dto.getJobTitle());
        employment.setStartDate(dto.getStartDate());
        employment.setEndDate(dto.getEndDate());
        EmploymentValidator.validate(employment);
        if (employment.getPerson().getId() != null && employmentsRepository
                .findByOrganizationAndPerson(organizationId, employment.getPerson().getId())
                .isPresent()) {
            throw new DuplicateEntityKeyException(MessageFormat.format(
                    "Person \"{0}\" is already employed by organization \"{1}\".",
                    employment.getPerson().getId(), organizationId));
        }

        if (employment.getPerson().getId() == null) {
            personsRepository.persist(employment.getPerson());
        }
        employmentsRepository.persist(employment);
        return mapper.toDTO(employment);
    }

    @Override
    public EmployeeDTO update(final UUID organizationId, final UUID employmentId,
            final UpdateEmploymentDTO dto) throws DataNotFoundException {
        final Employment current = organizationAccess.requireAdmin(organizationId);
        OrganizationsServiceImpl.requireActive(current.getOrganization());
        final Employment employment = employmentsRepository.findOne(organizationId, employmentId);
        EmploymentValidator.validateDates(dto.getStartDate(), dto.getEndDate());

        final LocalDate today = LocalDate.now();
        final boolean wasOwner = isActiveOwner(employment.getRole(), employment.getEndDate(),
                today);
        final boolean isOwner = isActiveOwner(dto.getRole(), dto.getEndDate(), today);
        final boolean grantsOwner = dto.getRole() == OrganizationRole.OWNER
                && employment.getRole() != OrganizationRole.OWNER;
        if (grantsOwner || wasOwner && !isOwner) {
            requireOwner(current);
        }
        if (wasOwner && !isOwner) {
            requireAnotherOwner(organizationId, today);
        }
        if (requestExecutionContext.isValidateOnly()) {
            return mapper.toDTO(employment);
        }

        employment.setJobTitle(dto.getJobTitle());
        employment.setRole(dto.getRole());
        employment.setStartDate(dto.getStartDate());
        employment.setEndDate(dto.getEndDate());
        return mapper.toDTO(employment);
    }

    @Override
    public void remove(final UUID organizationId, final UUID employmentId)
            throws DataNotFoundException {
        final Employment current = organizationAccess.requireAdmin(organizationId);
        OrganizationsServiceImpl.requireActive(current.getOrganization());
        final Employment employment = employmentsRepository.findOne(organizationId, employmentId);

        final LocalDate today = LocalDate.now();
        if (employment.getRole() == OrganizationRole.OWNER) {
            requireOwner(current);
        }
        if (isActiveOwner(employment.getRole(), employment.getEndDate(), today)) {
            requireAnotherOwner(organizationId, today);
        }
        employmentsRepository.remove(employment);
    }

    /**
     * The person given by ID, the person with the given email or a new natural person.
     */
    private Person resolvePerson(final AddEmployeeDTO dto) throws DataNotFoundException {
        if (dto.getPersonId() != null) {
            return personsRepository.readById(dto.getPersonId());
        }
        final String email = dto.getEmail() == null || dto.getEmail().isBlank()
                             ? null
                             : dto.getEmail().strip();
        if (email != null) {
            try {
                return personsRepository.readByEmail(email);
            } catch (final DataNotFoundException e) {
                // a new person is created below
            }
        }
        if (dto.getFirstName() == null || dto.getFirstName().isBlank()) {
            throw new InvalidEmploymentException(
                    "Either the ID or the first name of the employee is required.");
        }

        final Person person = new Person();
        person.setPersonType(PersonType.NATURAL);
        person.setFirstName(dto.getFirstName().strip());
        person.setLastName(dto.getLastName());
        person.setEmail(email);
        return person;
    }

    private static boolean isActiveOwner(final OrganizationRole role, final LocalDate endDate,
            final LocalDate date) {
        return role == OrganizationRole.OWNER && (endDate == null || !endDate.isBefore(date));
    }

    private static void requireOwner(final Employment current) {
        if (current.getRole() != OrganizationRole.OWNER) {
            throw new OrganizationAccessDeniedException(
                    "Only owners may grant or revoke the role owner.");
        }
    }

    private void requireAnotherOwner(final UUID organizationId, final LocalDate date) {
        if (employmentsRepository.countActiveByRole(organizationId, OrganizationRole.OWNER, date)
                <= 1) {
            throw new InvalidEmploymentException(MessageFormat.format(
                    "Organization \"{0}\" needs at least one owner.", organizationId));
        }
    }
}
