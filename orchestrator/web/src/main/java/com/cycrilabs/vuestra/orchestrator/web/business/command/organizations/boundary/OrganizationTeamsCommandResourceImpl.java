package com.cycrilabs.vuestra.orchestrator.web.business.command.organizations.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.organizations.boundary.OrganizationTeamsCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.organizations.boundary.OrganizationTeamsCommandResource;
import com.cycrilabs.vuestra.persons.api.organizations.entity.AddTeamMembersDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationAccessDeniedException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.SaveTeamDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.TeamDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class OrganizationTeamsCommandResourceImpl implements OrganizationTeamsCommandResource {
    private final OrganizationTeamsCommandService service;

    @Override
    public ProcessResponseDTO<TeamDTO> create(final UUID organizationId,
            final ProcessRequestDTO<SaveTeamDTO> request) {
        return answer(() -> service.create(organizationId, request));
    }

    @Override
    public ProcessResponseDTO<TeamDTO> update(final UUID organizationId, final UUID teamId,
            final ProcessRequestDTO<SaveTeamDTO> request) {
        return answer(() -> service.update(organizationId, teamId, request));
    }

    @Override
    public void delete(final UUID organizationId, final UUID teamId) {
        answer(() -> {
            service.delete(organizationId, teamId);
            return null;
        });
    }

    @Override
    public ProcessResponseDTO<TeamDTO> addMembers(final UUID organizationId, final UUID teamId,
            final ProcessRequestDTO<AddTeamMembersDTO> request) {
        return answer(() -> service.addMembers(organizationId, teamId, request));
    }

    @Override
    public void removeMember(final UUID organizationId, final UUID teamId,
            final UUID employmentId) {
        answer(() -> {
            service.removeMember(organizationId, teamId, employmentId);
            return null;
        });
    }

    private static <T> T answer(final Call<T> call) {
        try {
            return call.run();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        } catch (final OrganizationAccessDeniedException e) {
            throw new ForbiddenException(e.getMessage());
        }
    }

    @FunctionalInterface
    private interface Call<T> {
        T run() throws DataNotFoundException;
    }
}
