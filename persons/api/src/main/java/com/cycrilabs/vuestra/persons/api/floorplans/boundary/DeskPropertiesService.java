package com.cycrilabs.vuestra.persons.api.floorplans.boundary;

import java.util.List;
import java.util.UUID;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.PropertyEntityType;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionDTO;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionOrderDTO;
import com.cycrilabs.vuestra.properties.ext.entity.SavePropertyDefinitionDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Properties of the desks, parking spaces or meeting rooms of an organization, e.g. a monitor
 * or a standing desk; each type has its own definitions. All members read the definitions;
 * admins and owners change them, not in archived organizations. The values are set in the layout
 * of a floor plan ({@code marker.data.desk.properties}). Violated rules raise an
 * {@link com.cycrilabs.vuestra.persons.api.floorplans.entity.InvalidFloorPlanException} with the
 * error codes of {@code properties-ext}.
 */
public interface DeskPropertiesService {
    /**
     * The definitions, ordered by their position.
     */
    List<PropertyDefinitionDTO> list(UUID organizationId, PropertyEntityType type)
            throws DataNotFoundException;

    /**
     * Create a definition at the end of the list.
     */
    PropertyDefinitionDTO create(UUID organizationId, PropertyEntityType type,
            SavePropertyDefinitionDTO dto)
            throws DataNotFoundException;

    /**
     * Update a definition; values of desks that no longer fit it are removed from the desks and
     * the layouts.
     */
    PropertyDefinitionDTO update(UUID organizationId, PropertyEntityType type, String key,
            SavePropertyDefinitionDTO dto)
            throws DataNotFoundException;

    /**
     * Delete a definition and the values of the desks.
     */
    void delete(UUID organizationId, PropertyEntityType type, String key)
            throws DataNotFoundException;

    /**
     * Put the definitions into the order of the given keys, which must be all keys once.
     */
    List<PropertyDefinitionDTO> reorder(UUID organizationId, PropertyEntityType type,
            PropertyDefinitionOrderDTO dto)
            throws DataNotFoundException;
}
