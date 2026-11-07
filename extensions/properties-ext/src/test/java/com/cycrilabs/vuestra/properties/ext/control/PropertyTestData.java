package com.cycrilabs.vuestra.properties.ext.control;

import java.math.BigDecimal;
import java.util.List;

import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionDTO;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionEntity;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyType;
import com.cycrilabs.vuestra.properties.ext.entity.SavePropertyDefinitionDTO;
import com.cycrilabs.vuestra.properties.ext.entity.SelectOptionDTO;

final class PropertyTestData {
    static final class Definition extends PropertyDefinitionEntity {
    }

    private PropertyTestData() {
    }

    static PropertyDefinitionDTO definition(final String key, final PropertyType type) {
        final PropertyDefinitionDTO definition = new PropertyDefinitionDTO();
        definition.setKey(key);
        definition.setName(key);
        definition.setType(type);
        return definition;
    }

    static PropertyDefinitionDTO number(final String key, final Integer min, final Integer max) {
        final PropertyDefinitionDTO definition = definition(key, PropertyType.NUMBER);
        definition.setMin(min == null ? null : BigDecimal.valueOf(min));
        definition.setMax(max == null ? null : BigDecimal.valueOf(max));
        return definition;
    }

    static PropertyDefinitionDTO select(final String key, final PropertyType type,
            final String... values) {
        final PropertyDefinitionDTO definition = definition(key, type);
        definition.setOptions(List.of(values).stream()
                .map(value -> new SelectOptionDTO(value, value.toUpperCase()))
                .toList());
        return definition;
    }

    static SavePropertyDefinitionDTO save(final String name, final PropertyType type) {
        final SavePropertyDefinitionDTO dto = new SavePropertyDefinitionDTO();
        dto.setName(name);
        dto.setType(type);
        return dto;
    }

    static Definition entity(final String name, final PropertyType type) {
        final Definition entity = new Definition();
        PropertyDefinitions.apply(save(name, type).getType().hasOptions()
                ? withOptions(save(name, type), "A") : save(name, type), entity);
        return entity;
    }

    static SavePropertyDefinitionDTO withOptions(final SavePropertyDefinitionDTO dto,
            final String... labels) {
        dto.setOptions(List.of(labels).stream()
                .map(label -> new SelectOptionDTO(null, label))
                .toList());
        return dto;
    }
}
