package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.boundary;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.boundary.DeskPropertiesCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.CreateDeskPropertyProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.DeleteDeskPropertyProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.FloorPlanProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.ReorderDeskPropertiesProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.UpdateDeskPropertyProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.organizations.boundary.OrganizationsCommandServiceImpl;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.api.organizations.boundary.OrganizationsService;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionDTO;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionOrderDTO;
import com.cycrilabs.vuestra.properties.ext.entity.SavePropertyDefinitionDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Checks membership and the role admin or owner before starting a process, see
 * {@link OrganizationsCommandServiceImpl}.
 */
@RequiredArgsConstructor
@RequestScoped
public class DeskPropertiesCommandServiceImpl implements DeskPropertiesCommandService {
    private final ProcessStarter processStarter;
    private final OrganizationsService organizationsService;

    @Override
    public ProcessResponseDTO<PropertyDefinitionDTO> create(final UUID organizationId,
            final ProcessRequestDTO<SavePropertyDefinitionDTO> request, final DeskType type)
            throws DataNotFoundException {
        requireAdmin(organizationId);
        return processStarter.startProcess(CreateDeskPropertyProcess.class, request,
                variables(organizationId, type));
    }

    @Override
    public ProcessResponseDTO<PropertyDefinitionDTO> update(final UUID organizationId,
            final String key, final ProcessRequestDTO<SavePropertyDefinitionDTO> request,
            final DeskType type) throws DataNotFoundException {
        requireAdmin(organizationId);
        return processStarter.startProcess(UpdateDeskPropertyProcess.class, request,
                variables(organizationId, key, type));
    }

    @Override
    public void delete(final UUID organizationId, final String key, final DeskType type)
            throws DataNotFoundException {
        requireAdmin(organizationId);
        processStarter.startProcess(DeleteDeskPropertyProcess.class,
                variables(organizationId, key, type));
    }

    @Override
    public ProcessResponseDTO<List<PropertyDefinitionDTO>> reorder(final UUID organizationId,
            final ProcessRequestDTO<PropertyDefinitionOrderDTO> request, final DeskType type)
            throws DataNotFoundException {
        requireAdmin(organizationId);
        return processStarter.startProcess(ReorderDeskPropertiesProcess.class, request,
                variables(organizationId, type));
    }

    private void requireAdmin(final UUID organizationId) throws DataNotFoundException {
        OrganizationsCommandServiceImpl.requireRole(organizationsService, organizationId,
                OrganizationsCommandServiceImpl.ADMIN_ROLES);
    }

    private static Map<String, Object> variables(final UUID organizationId,
            final DeskType type) {
        return Map.of(FloorPlanProcessConstants.ORGANIZATION_ID, organizationId,
                FloorPlanProcessConstants.DESK_TYPE, type.name());
    }

    private static Map<String, Object> variables(final UUID organizationId, final String key,
            final DeskType type) {
        return Map.of(FloorPlanProcessConstants.ORGANIZATION_ID, organizationId,
                FloorPlanProcessConstants.PROPERTY_KEY, key,
                FloorPlanProcessConstants.DESK_TYPE, type.name());
    }
}
