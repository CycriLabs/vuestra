package com.cycrilabs.vuestra.orchestrator.web.business.query.organizations.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.orchestrator.api.business.query.organizations.boundary.OrganizationEmployeesQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.organizations.boundary.OrganizationEmployeesQueryResource;
import com.cycrilabs.vuestra.persons.api.organizations.entity.EmployeeDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.EmployeesRequestDTO;
import com.cycrilabs.vuestra.persons.client.rest.organizations.entity.EmployeesRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class OrganizationEmployeesQueryResourceImpl implements OrganizationEmployeesQueryResource {
    private final OrganizationEmployeesQueryService service;

    @Override
    public ListDTO<EmployeeDTO> read(final UUID organizationId,
            final EmployeesRequestParamDTO requestParams) {
        try {
            return service.read(organizationId,
                    ListRequestParamMapper.apply(EmployeesRequestDTO.builder(), requestParams)
                            .search(requestParams.getSearch())
                            .role(requestParams.getRole())
                            .includeFormer(requestParams.isIncludeFormer())
                            .teamId(requestParams.getTeamId())
                            .build());
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }
}
