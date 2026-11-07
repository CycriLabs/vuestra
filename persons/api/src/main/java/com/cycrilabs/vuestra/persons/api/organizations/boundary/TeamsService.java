package com.cycrilabs.vuestra.persons.api.organizations.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.persons.api.organizations.entity.AddTeamMembersDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.SaveTeamDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.TeamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Teams of an organization of the current person, with the same access rules as
 * {@link OrganizationsService}: all members read them, admins and owners change them, and
 * archived organizations are read-only. Violated rules raise an
 * {@link com.cycrilabs.vuestra.persons.api.organizations.entity.InvalidTeamException}.
 */
public interface TeamsService {
    /**
     * The teams of the organization with their number of members, ordered by name.
     */
    ListDTO<TeamDTO> list(UUID organizationId) throws DataNotFoundException;

    /**
     * A team with its members.
     */
    TeamDTO read(UUID organizationId, UUID teamId) throws DataNotFoundException;

    /**
     * Create a team; names are unique per organization, ignoring case.
     */
    TeamDTO create(UUID organizationId, SaveTeamDTO dto) throws DataNotFoundException;

    TeamDTO update(UUID organizationId, UUID teamId, SaveTeamDTO dto)
            throws DataNotFoundException;

    /**
     * Delete a team; its members stay employed.
     */
    void delete(UUID organizationId, UUID teamId) throws DataNotFoundException;

    /**
     * Add active employments of the organization to the team; members are skipped.
     *
     * @return the team with its members
     */
    TeamDTO addMembers(UUID organizationId, UUID teamId, AddTeamMembersDTO dto)
            throws DataNotFoundException;

    /**
     * Remove an employment from the team; nothing happens if it is no member.
     */
    void removeMember(UUID organizationId, UUID teamId, UUID employmentId)
            throws DataNotFoundException;
}
