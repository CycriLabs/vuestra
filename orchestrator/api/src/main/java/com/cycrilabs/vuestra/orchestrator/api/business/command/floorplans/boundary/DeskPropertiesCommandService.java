package com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionDTO;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionOrderDTO;
import com.cycrilabs.vuestra.properties.ext.entity.SavePropertyDefinitionDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Commands on the properties of the desks of a type of an organization; require the role admin or
 * owner, with the same errors as {@link FloorPlansCommandService}.
 */
public interface DeskPropertiesCommandService {
    ProcessResponseDTO<PropertyDefinitionDTO> create(@NotNull final UUID organizationId,
            @NotNull @Valid final ProcessRequestDTO<SavePropertyDefinitionDTO> request,
            @NotNull final DeskType type) throws DataNotFoundException;

    ProcessResponseDTO<PropertyDefinitionDTO> update(@NotNull final UUID organizationId,
            @NotNull final String key,
            @NotNull @Valid final ProcessRequestDTO<SavePropertyDefinitionDTO> request,
            @NotNull final DeskType type) throws DataNotFoundException;

    void delete(@NotNull final UUID organizationId, @NotNull final String key,
            @NotNull final DeskType type) throws DataNotFoundException;

    ProcessResponseDTO<List<PropertyDefinitionDTO>> reorder(@NotNull final UUID organizationId,
            @NotNull @Valid final ProcessRequestDTO<PropertyDefinitionOrderDTO> request,
            @NotNull final DeskType type) throws DataNotFoundException;
}
