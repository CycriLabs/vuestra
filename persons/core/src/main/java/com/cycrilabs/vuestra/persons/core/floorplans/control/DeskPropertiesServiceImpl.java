package com.cycrilabs.vuestra.persons.core.floorplans.control;

import java.text.MessageFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.persons.api.floorplans.boundary.DeskPropertiesService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanVersionConflictException;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.InvalidFloorPlanException;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.PropertyEntityType;
import com.cycrilabs.vuestra.persons.api.organizations.entity.InvalidOrganizationException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationAccessDeniedException;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.FloorPlansRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.PropertyDefinitionsRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.Desk;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlan;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.PropertyDefinition;
import com.cycrilabs.vuestra.persons.core.organizations.control.OrganizationAccess;
import com.cycrilabs.vuestra.persons.core.organizations.control.OrganizationsServiceImpl;
import com.cycrilabs.vuestra.persons.core.organizations.entity.Employment;
import com.cycrilabs.vuestra.properties.ext.control.PropertyDefinitions;
import com.cycrilabs.vuestra.properties.ext.control.PropertyValues;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionDTO;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionOrderDTO;
import com.cycrilabs.vuestra.properties.ext.entity.SavePropertyDefinitionDTO;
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
        InvalidOrganizationException.class, InvalidFloorPlanException.class,
        FloorPlanVersionConflictException.class })
public class DeskPropertiesServiceImpl implements DeskPropertiesService {
    private final OrganizationAccess organizationAccess;
    private final PropertyDefinitionsRepository propertyDefinitionsRepository;
    private final FloorPlansRepository floorPlansRepository;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    public List<PropertyDefinitionDTO> list(final UUID organizationId,
            final PropertyEntityType type) throws DataNotFoundException {
        organizationAccess.requireMember(organizationId);
        return PropertyDefinitions.toDTOs(definitions(organizationId, type));
    }

    @Override
    public PropertyDefinitionDTO create(final UUID organizationId,
            final PropertyEntityType type, final SavePropertyDefinitionDTO dto)
            throws DataNotFoundException {
        final Employment current = requireChangeable(organizationId);
        final List<PropertyDefinition> definitions = definitions(organizationId, type);
        requireValid(PropertyDefinitions.validate(dto, type.supportedTypes(), null,
                definitions));

        final PropertyDefinition entity = new PropertyDefinition();
        entity.setOrganization(current.getOrganization());
        entity.setEntityType(type);
        entity.setPosition(definitions.stream()
                .mapToInt(PropertyDefinition::getPosition)
                .max()
                .orElse(-1) + 1);
        PropertyDefinitions.apply(dto, entity);
        propertyDefinitionsRepository.persist(entity);
        return PropertyDefinitions.toDTO(entity);
    }

    @Override
    public PropertyDefinitionDTO update(final UUID organizationId,
            final PropertyEntityType type, final String key, final SavePropertyDefinitionDTO dto)
            throws DataNotFoundException {
        requireChangeable(organizationId);
        final List<PropertyDefinition> definitions = definitions(organizationId, type);
        final PropertyDefinition entity = find(definitions, organizationId, key);
        requireValid(PropertyDefinitions.validate(dto, type.supportedTypes(), entity,
                definitions.stream().filter(definition -> definition != entity).toList()));
        if (requestExecutionContext.isValidateOnly()) {
            return PropertyDefinitions.toDTO(entity);
        }

        PropertyDefinitions.apply(dto, entity);
        removeInvalidValues(organizationId, type, PropertyDefinitions.toDTOs(definitions));
        return PropertyDefinitions.toDTO(entity);
    }

    @Override
    public void delete(final UUID organizationId, final PropertyEntityType type,
            final String key) throws DataNotFoundException {
        requireChangeable(organizationId);
        final List<PropertyDefinition> definitions = definitions(organizationId, type);
        final PropertyDefinition entity = find(definitions, organizationId, key);
        if (requestExecutionContext.isValidateOnly()) {
            return;
        }

        propertyDefinitionsRepository.remove(entity);
        removeInvalidValues(organizationId, type, PropertyDefinitions.toDTOs(definitions.stream()
                .filter(definition -> definition != entity)
                .toList()));
    }

    @Override
    public List<PropertyDefinitionDTO> reorder(final UUID organizationId,
            final PropertyEntityType type, final PropertyDefinitionOrderDTO dto)
            throws DataNotFoundException {
        requireChangeable(organizationId);
        final List<PropertyDefinition> definitions = definitions(organizationId, type);
        requireValid(PropertyDefinitions.reorder(definitions, dto.getKeys()));
        return PropertyDefinitions.toDTOs(definitions);
    }

    /**
     * Removes the values that no longer fit the definitions from the desks of the type and their
     * markers in the layouts of all floor plans of the organization. Changed layouts get a new
     * version, so editors with the old one have to reload.
     */
    private void removeInvalidValues(final UUID organizationId, final PropertyEntityType type,
            final List<PropertyDefinitionDTO> definitions) {
        final Map<String, PropertyDefinitionDTO> byKey = definitions.stream()
                .collect(Collectors.toMap(PropertyDefinitionDTO::getKey, Function.identity()));
        for (final FloorPlan floorPlan : floorPlansRepository.findByOrganizationId(
                organizationId)) {
            FloorPlanLayouts.replaceDeskProperties(floorPlan.getLayout(),
                            (deskType, values) -> deskType.propertyEntityType() == type
                                    ? validValues(byKey, values) : values)
                    .ifPresent(floorPlan::setLayout);
            for (final Desk desk : floorPlan.getDesks()) {
                if (desk.getType().propertyEntityType() != type) {
                    continue;
                }
                final Map<String, Object> valid = validValues(byKey, desk.getProperties());
                if (!valid.equals(desk.getProperties())) {
                    desk.setProperties(valid);
                }
            }
        }
    }

    private static Map<String, Object> validValues(
            final Map<String, PropertyDefinitionDTO> definitions,
            final Map<String, Object> values) {
        final Map<String, Object> valid = new LinkedHashMap<>();
        values.forEach((key, value) -> {
            final PropertyDefinitionDTO definition = definitions.get(key);
            if (definition != null && !PropertyValues.isEmpty(value)
                    && PropertyValues.validateValue(definition, value, key).isEmpty()) {
                valid.put(key, value);
            }
        });
        return valid;
    }

    private List<PropertyDefinition> definitions(final UUID organizationId,
            final PropertyEntityType type) {
        return propertyDefinitionsRepository.findByOrganization(organizationId, type);
    }

    private static PropertyDefinition find(final List<PropertyDefinition> definitions,
            final UUID organizationId, final String key) throws DataNotFoundException {
        return definitions.stream()
                .filter(definition -> definition.getKey().equals(key))
                .findFirst()
                .orElseThrow(() -> new DataNotFoundException(MessageFormat.format(
                        "Desk property \"{0}\" not found in organization \"{1}\".", key,
                        organizationId)));
    }

    private Employment requireChangeable(final UUID organizationId)
            throws DataNotFoundException {
        final Employment current = organizationAccess.requireAdmin(organizationId);
        OrganizationsServiceImpl.requireActive(current.getOrganization());
        return current;
    }

    private static void requireValid(final List<APIErrorDetailDTO> errors) {
        if (!errors.isEmpty()) {
            throw new InvalidFloorPlanException(errors);
        }
    }
}
