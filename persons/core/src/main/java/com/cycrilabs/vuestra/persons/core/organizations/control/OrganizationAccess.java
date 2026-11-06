package com.cycrilabs.vuestra.persons.core.organizations.control;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationAccessDeniedException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationRole;
import com.cycrilabs.vuestra.persons.core.organizations.boundary.EmploymentsRepository;
import com.cycrilabs.vuestra.persons.core.organizations.entity.Employment;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Checks the role of the current person within an organization; reusable by every domain that
 * belongs to organizations, e.g. floor plans. Members are persons with an active employment, i.e.
 * one that has not ended. Non-members get a {@link DataNotFoundException}, so that the existence
 * of the organization is not revealed; members lacking a role get an
 * {@link OrganizationAccessDeniedException}.
 */
@RequiredArgsConstructor
@RequestScoped
public class OrganizationAccess {
    private static final Set<OrganizationRole> ADMIN_ROLES =
            EnumSet.of(OrganizationRole.OWNER, OrganizationRole.ADMIN);

    private final AuthenticatedUser authenticatedUser;
    private final EmploymentsRepository employmentsRepository;

    /**
     * The person connected to the login, if any.
     */
    @NotNull
    public Optional<UUID> currentPersonId() {
        final String personId = authenticatedUser.getPersonId();
        if (personId == null || personId.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(UUID.fromString(personId));
        } catch (final IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    /**
     * The person connected to the login.
     *
     * @throws OrganizationAccessDeniedException
     *         if no person is connected to the login
     */
    @NotNull
    public UUID requireCurrentPersonId() {
        return currentPersonId().orElseThrow(() -> new OrganizationAccessDeniedException(
                "No person is connected to the login."));
    }

    /**
     * The active employment of the current person by the organization.
     */
    @NotNull
    public Employment requireMember(@NotNull final UUID organizationId)
            throws DataNotFoundException {
        return currentMembership(organizationId).orElseThrow(
                () -> new DataNotFoundException(MessageFormat.format(
                        "Organization \"{0}\" not found.", organizationId)));
    }

    /**
     * The active employment of the current person by the organization, with the role admin or
     * owner.
     */
    @NotNull
    public Employment requireAdmin(@NotNull final UUID organizationId)
            throws DataNotFoundException {
        return requireRole(organizationId, ADMIN_ROLES);
    }

    /**
     * The active employment of the current person by the organization, with the role owner.
     */
    @NotNull
    public Employment requireOwner(@NotNull final UUID organizationId)
            throws DataNotFoundException {
        return requireRole(organizationId, EnumSet.of(OrganizationRole.OWNER));
    }

    /**
     * The role of the current person within the organization, if the person is a member.
     */
    @NotNull
    public Optional<OrganizationRole> roleOf(@NotNull final UUID organizationId) {
        return currentMembership(organizationId).map(Employment::getRole);
    }

    /**
     * Whether the current person is an admin or owner of the organization.
     */
    public boolean isAdmin(@NotNull final UUID organizationId) {
        return roleOf(organizationId).filter(ADMIN_ROLES::contains).isPresent();
    }

    /**
     * Whether the person is employed by the organization on the given date, i.e. the employment
     * has started and not yet ended.
     */
    public boolean isEmployed(@NotNull final UUID organizationId, @NotNull final UUID personId,
            @NotNull final LocalDate date) {
        return employmentsRepository.findByOrganizationAndPerson(organizationId, personId)
                .filter(employment -> employment.isActiveOn(date))
                .isPresent();
    }

    private Employment requireRole(final UUID organizationId,
            final Set<OrganizationRole> roles) throws DataNotFoundException {
        final Employment employment = requireMember(organizationId);
        if (!roles.contains(employment.getRole())) {
            throw new OrganizationAccessDeniedException(MessageFormat.format(
                    "The role {0} within organization \"{1}\" does not allow this; required is "
                            + "one of {2}.", employment.getRole(), organizationId, roles));
        }
        return employment;
    }

    private Optional<Employment> currentMembership(final UUID organizationId) {
        return currentPersonId()
                .flatMap(personId -> employmentsRepository.findByOrganizationAndPerson(
                        organizationId, personId))
                .filter(employment -> !employment.hasEndedBefore(LocalDate.now()));
    }
}
