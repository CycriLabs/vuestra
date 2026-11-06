package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.boundary;

import java.text.MessageFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseMetadataDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.boundary.FloorPlansCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.entity.FloorPlanImageDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.entity.UploadFloorPlanImageProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary.FloorPlansQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.CreateFloorPlanClosureProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.CreateFloorPlanProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.DeleteFloorPlanClosureProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.DeleteFloorPlanProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.FloorPlanImageUploadController;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.FloorPlanProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.SaveFloorPlanLayoutProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.UpdateDeskBookingSettingsProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.UpdateFloorPlanProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.organizations.boundary.OrganizationsCommandServiceImpl;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateFloorPlanClosureDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateFloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSettingsDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanClosureDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.SaveFloorPlanLayoutDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateDeskBookingSettingsDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateFloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.organizations.boundary.OrganizationsService;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonStatus;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Checks membership, the role admin or owner and that the floor plan belongs to the organization
 * before starting a process, see {@link OrganizationsCommandServiceImpl}.
 */
@RequiredArgsConstructor
@RequestScoped
public class FloorPlansCommandServiceImpl implements FloorPlansCommandService {
    private final ProcessStarter processStarter;
    private final OrganizationsService organizationsService;
    private final FloorPlansQueryService floorPlansQueryService;
    private final FloorPlanImageUploadController imageUploadController;

    @Override
    public ProcessResponseDTO<FloorPlanDTO> create(final UUID organizationId,
            final ProcessRequestDTO<CreateFloorPlanDTO> request) throws DataNotFoundException {
        requireAdmin(organizationId);
        return processStarter.startProcess(CreateFloorPlanProcess.class, request,
                Map.of(FloorPlanProcessConstants.ORGANIZATION_ID, organizationId));
    }

    @Override
    public ProcessResponseDTO<FloorPlanDTO> update(final UUID organizationId,
            final UUID floorPlanId, final ProcessRequestDTO<UpdateFloorPlanDTO> request)
            throws DataNotFoundException {
        requireAdmin(organizationId, floorPlanId);
        return processStarter.startProcess(UpdateFloorPlanProcess.class, request,
                variables(organizationId, floorPlanId));
    }

    @Override
    public ProcessResponseDTO<FloorPlanDTO> saveLayout(final UUID organizationId,
            final UUID floorPlanId, final ProcessRequestDTO<SaveFloorPlanLayoutDTO> request)
            throws DataNotFoundException {
        requireAdmin(organizationId, floorPlanId);
        return processStarter.startProcess(SaveFloorPlanLayoutProcess.class, request,
                variables(organizationId, floorPlanId));
    }

    @Override
    public ProcessResponseDTO<FloorPlanImageDTO> uploadImage(final UUID organizationId,
            final UUID floorPlanId, final UploadFloorPlanImageProcessRequestDTO request)
            throws DataNotFoundException {
        final OrganizationDTO organization = requireAdmin(organizationId, floorPlanId);
        if (organization.getStatus() == PersonStatus.ARCHIVED) {
            throw new BadRequestException(MessageFormat.format(
                    "Organization \"{0}\" is archived and cannot be changed.", organizationId));
        }
        final FloorPlanImageDTO image = imageUploadController.upload(floorPlanId,
                request.getPayload() == null ? null : request.getPayload().getData(),
                request.getFile());
        final ProcessResponseDTO<FloorPlanImageDTO> response = new ProcessResponseDTO<>();
        response.setMetadata(new ProcessResponseMetadataDTO());
        response.setData(image);
        return response;
    }

    @Override
    public void delete(final UUID organizationId, final UUID floorPlanId)
            throws DataNotFoundException {
        requireAdmin(organizationId, floorPlanId);
        processStarter.startProcess(DeleteFloorPlanProcess.class,
                variables(organizationId, floorPlanId));
    }

    @Override
    public ProcessResponseDTO<FloorPlanClosureDTO> createClosure(final UUID organizationId,
            final UUID floorPlanId, final ProcessRequestDTO<CreateFloorPlanClosureDTO> request)
            throws DataNotFoundException {
        requireAdmin(organizationId, floorPlanId);
        return processStarter.startProcess(CreateFloorPlanClosureProcess.class, request,
                variables(organizationId, floorPlanId));
    }

    @Override
    public void deleteClosure(final UUID organizationId, final UUID floorPlanId,
            final UUID closureId) throws DataNotFoundException {
        requireAdmin(organizationId, floorPlanId);
        final Map<String, Object> variables = new HashMap<>(variables(organizationId,
                floorPlanId));
        variables.put(FloorPlanProcessConstants.CLOSURE_ID, closureId);
        processStarter.startProcess(DeleteFloorPlanClosureProcess.class, variables);
    }

    @Override
    public ProcessResponseDTO<DeskBookingSettingsDTO> updateSettings(final UUID organizationId,
            final ProcessRequestDTO<UpdateDeskBookingSettingsDTO> request)
            throws DataNotFoundException {
        requireAdmin(organizationId);
        return processStarter.startProcess(UpdateDeskBookingSettingsProcess.class, request,
                Map.of(FloorPlanProcessConstants.ORGANIZATION_ID, organizationId));
    }

    private OrganizationDTO requireAdmin(final UUID organizationId)
            throws DataNotFoundException {
        return OrganizationsCommandServiceImpl.requireRole(organizationsService, organizationId,
                OrganizationsCommandServiceImpl.ADMIN_ROLES);
    }

    private OrganizationDTO requireAdmin(final UUID organizationId, final UUID floorPlanId)
            throws DataNotFoundException {
        final OrganizationDTO organization = requireAdmin(organizationId);
        floorPlansQueryService.read(organizationId, floorPlanId);
        return organization;
    }

    private static Map<String, Object> variables(final UUID organizationId,
            final UUID floorPlanId) {
        return Map.of(FloorPlanProcessConstants.ORGANIZATION_ID, organizationId,
                ProcessConstants.ENTITY_ID, floorPlanId);
    }
}
