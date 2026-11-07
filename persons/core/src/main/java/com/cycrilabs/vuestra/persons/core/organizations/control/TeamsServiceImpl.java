package com.cycrilabs.vuestra.persons.core.organizations.control;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.persons.api.organizations.boundary.TeamsService;
import com.cycrilabs.vuestra.persons.api.organizations.entity.AddTeamMembersDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.InvalidOrganizationException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.InvalidTeamException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationAccessDeniedException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.SaveTeamDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.TeamDTO;
import com.cycrilabs.vuestra.persons.core.organizations.boundary.EmploymentsRepository;
import com.cycrilabs.vuestra.persons.core.organizations.boundary.TeamsRepository;
import com.cycrilabs.vuestra.persons.core.organizations.entity.Employment;
import com.cycrilabs.vuestra.persons.core.organizations.entity.Team;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

/**
 * In validate only mode, the rules are checked but nothing is written. Domain exceptions do not
 * roll back the transaction, so that a process may report them after a validating run.
 */
@RequiredArgsConstructor
@RequestScoped
@Transactional(dontRollbackOn = { OrganizationAccessDeniedException.class,
        InvalidOrganizationException.class, InvalidTeamException.class })
public class TeamsServiceImpl implements TeamsService {
    private static final Comparator<Employment> BY_NAME = Comparator
            .comparing((Employment e) -> lower(e.getPerson().getLastName()))
            .thenComparing(e -> lower(e.getPerson().getFirstName()))
            .thenComparing(Employment::getId);

    private final OrganizationAccess organizationAccess;
    private final TeamMapper mapper;
    private final TeamsRepository teamsRepository;
    private final EmploymentsRepository employmentsRepository;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    public ListDTO<TeamDTO> list(final UUID organizationId) throws DataNotFoundException {
        organizationAccess.requireMember(organizationId);
        final List<Team> teams = teamsRepository.findByOrganization(organizationId);
        final Map<UUID, Long> counts = teamsRepository.countMembers(
                teams.stream().map(Team::getId).toList());
        final List<TeamDTO> data = teams.stream()
                .map(team -> {
                    final TeamDTO dto = mapper.toDTO(team);
                    dto.setMemberCount(counts.getOrDefault(team.getId(), 0L));
                    return dto;
                })
                .toList();
        return new ListDTO<>(data, (long) data.size());
    }

    @Override
    public TeamDTO read(final UUID organizationId, final UUID teamId)
            throws DataNotFoundException {
        organizationAccess.requireMember(organizationId);
        return toDetailDTO(teamsRepository.findOne(organizationId, teamId));
    }

    @Override
    public TeamDTO create(final UUID organizationId, final SaveTeamDTO dto)
            throws DataNotFoundException {
        final Person organization = requireChangeable(organizationId).getOrganization();
        final String name = dto.getName().strip();
        requireUniqueName(organizationId, name, null);

        final Team team = new Team();
        team.setOrganization(organization);
        team.setName(name);
        team.setDescription(blankToNull(dto.getDescription()));
        teamsRepository.persist(team);
        return toDetailDTO(team);
    }

    @Override
    public TeamDTO update(final UUID organizationId, final UUID teamId, final SaveTeamDTO dto)
            throws DataNotFoundException {
        requireChangeable(organizationId);
        final Team team = teamsRepository.findOne(organizationId, teamId);
        final String name = dto.getName().strip();
        requireUniqueName(organizationId, name, teamId);
        if (requestExecutionContext.isValidateOnly()) {
            return toDetailDTO(team);
        }

        team.setName(name);
        team.setDescription(blankToNull(dto.getDescription()));
        return toDetailDTO(team);
    }

    @Override
    public void delete(final UUID organizationId, final UUID teamId)
            throws DataNotFoundException {
        requireChangeable(organizationId);
        final Team team = teamsRepository.findOne(organizationId, teamId);
        final List<APIErrorDetailDTO> uses = teamsRepository.findUses(teamId).stream()
                .map(use -> APIErrorDetailDTO.builder()
                        .errorCode(InvalidTeamException.TEAM_IN_USE)
                        .source(use.source())
                        .detail(MessageFormat.format("Team \"{0}\" restricts \"{1}\".",
                                team.getName(), use.label()))
                        .value(use.label())
                        .build())
                .toList();
        if (!uses.isEmpty()) {
            throw new InvalidTeamException(uses);
        }
        teamsRepository.remove(team);
    }

    @Override
    public TeamDTO addMembers(final UUID organizationId, final UUID teamId,
            final AddTeamMembersDTO dto) throws DataNotFoundException {
        requireChangeable(organizationId);
        final Team team = teamsRepository.findOne(organizationId, teamId);
        final LocalDate today = LocalDate.now();
        final List<Employment> employments = new ArrayList<>();
        final List<APIErrorDetailDTO> errors = new ArrayList<>();
        for (int i = 0; i < dto.getEmploymentIds().size(); i++) {
            final UUID employmentId = dto.getEmploymentIds().get(i);
            try {
                final Employment employment = employmentsRepository.findOne(organizationId,
                        employmentId);
                if (employment.hasEndedBefore(today)) {
                    throw new DataNotFoundException("ended");
                }
                employments.add(employment);
            } catch (final DataNotFoundException e) {
                errors.add(APIErrorDetailDTO.builder()
                        .errorCode(InvalidTeamException.TEAM_MEMBER_NOT_EMPLOYED)
                        .source("employmentIds[" + i + "]")
                        .detail(MessageFormat.format("Employment \"{0}\" is no active "
                                + "employment of organization \"{1}\".", employmentId,
                                organizationId))
                        .value(employmentId)
                        .build());
            }
        }
        if (!errors.isEmpty()) {
            throw new InvalidTeamException(errors);
        }
        if (!requestExecutionContext.isValidateOnly()) {
            team.getMembers().addAll(employments);
        }
        return toDetailDTO(team);
    }

    @Override
    public void removeMember(final UUID organizationId, final UUID teamId,
            final UUID employmentId) throws DataNotFoundException {
        requireChangeable(organizationId);
        final Team team = teamsRepository.findOne(organizationId, teamId);
        if (!requestExecutionContext.isValidateOnly()) {
            team.getMembers().removeIf(member -> member.getId().equals(employmentId));
        }
    }

    private Employment requireChangeable(final UUID organizationId)
            throws DataNotFoundException {
        final Employment current = organizationAccess.requireAdmin(organizationId);
        OrganizationsServiceImpl.requireActive(current.getOrganization());
        return current;
    }

    private void requireUniqueName(final UUID organizationId, final String name,
            final UUID teamId) {
        if (teamsRepository.existsByName(organizationId, name, teamId)) {
            throw new InvalidTeamException(InvalidTeamException.TEAM_NAME_DUPLICATE, "name",
                    MessageFormat.format("A team named \"{0}\" already exists.", name), name);
        }
    }

    private TeamDTO toDetailDTO(final Team team) {
        final TeamDTO dto = mapper.toDTO(team);
        dto.setMembers(team.getMembers().stream()
                .sorted(BY_NAME)
                .map(mapper::toMemberDTO)
                .toList());
        dto.setMemberCount(dto.getMembers().size());
        return dto;
    }

    private static String lower(final String text) {
        return text == null ? "" : text.toLowerCase(Locale.ROOT);
    }

    private static String blankToNull(final String text) {
        return text == null || text.isBlank() ? null : text.strip();
    }
}
