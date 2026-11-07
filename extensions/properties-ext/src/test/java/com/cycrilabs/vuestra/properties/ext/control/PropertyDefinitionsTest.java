package com.cycrilabs.vuestra.properties.ext.control;

import static com.cycrilabs.vuestra.properties.ext.control.PropertyTestData.entity;
import static com.cycrilabs.vuestra.properties.ext.control.PropertyTestData.save;
import static com.cycrilabs.vuestra.properties.ext.control.PropertyTestData.withOptions;
import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.properties.ext.control.PropertyTestData.Definition;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionDTO;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyType;
import com.cycrilabs.vuestra.properties.ext.entity.SavePropertyDefinitionDTO;
import com.cycrilabs.vuestra.properties.ext.entity.SelectOptionDTO;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

class PropertyDefinitionsTest {
    private static final Set<PropertyType> ALL = EnumSet.allOf(PropertyType.class);

    private static List<String> codes(final List<APIErrorDetailDTO> errors) {
        return errors.stream().map(APIErrorDetailDTO::getErrorCode).toList();
    }

    @Test
    void keyIsTheSlugOfTheName() {
        assertThat(PropertyDefinitions.keyOf("Standing Desk")).isEqualTo("standing-desk");
        assertThat(PropertyDefinitions.keyOf("Größe (Zoll)")).isEqualTo("grosse-zoll");
        assertThat(PropertyDefinitions.keyOf("!!!")).isEqualTo("property");
    }

    @Test
    void acceptsAValidDefinition() {
        final SavePropertyDefinitionDTO dto = save("Monitor size", PropertyType.NUMBER);
        dto.setMin(BigDecimal.valueOf(10));
        dto.setMax(BigDecimal.valueOf(50));
        dto.setDefaultValue(new BigDecimal("24"));

        assertThat(PropertyDefinitions.validate(dto, ALL, null, List.of())).isEmpty();
    }

    @Test
    void rejectsDuplicateNamesAndKeys() {
        final List<Definition> others = List.of(entity("Monitor", PropertyType.CHECKBOX));

        assertThat(codes(PropertyDefinitions.validate(save("monitor", PropertyType.TEXT), ALL,
                null, others))).containsExactly(PropertyDefinitions.PROPERTY_NAME_DUPLICATE);
        // a different name with the same slug would collide with the key
        assertThat(codes(PropertyDefinitions.validate(save("Monitor!", PropertyType.TEXT), ALL,
                null, others))).containsExactly(PropertyDefinitions.PROPERTY_NAME_DUPLICATE);
    }

    @Test
    void rejectsTypeChangesAndUnsupportedTypes() {
        final Definition current = entity("Monitor", PropertyType.CHECKBOX);

        assertThat(codes(PropertyDefinitions.validate(save("Monitor", PropertyType.TEXT), ALL,
                current, List.of()))).containsExactly(PropertyDefinitions.PROPERTY_TYPE_CHANGED);
        assertThat(codes(PropertyDefinitions.validate(save("Color", PropertyType.COLOR),
                EnumSet.of(PropertyType.TEXT), null, List.of())))
                .containsExactly(PropertyDefinitions.PROPERTY_TYPE_NOT_SUPPORTED);
    }

    @Test
    void rejectsInvalidRangesOptionsAndDefaults() {
        final SavePropertyDefinitionDTO range = save("Size", PropertyType.RANGE);
        range.setMin(BigDecimal.TEN);
        range.setMax(BigDecimal.ONE);
        range.setStep(BigDecimal.ZERO);
        assertThat(codes(PropertyDefinitions.validate(range, ALL, null, List.of())))
                .containsExactly(PropertyDefinitions.PROPERTY_RANGE_INVALID,
                        PropertyDefinitions.PROPERTY_RANGE_INVALID);

        assertThat(codes(PropertyDefinitions.validate(save("Dock", PropertyType.SELECT), ALL,
                null, List.of()))).containsExactly(PropertyDefinitions.PROPERTY_OPTIONS_INVALID);
        assertThat(codes(PropertyDefinitions.validate(withOptions(save("Dock",
                        PropertyType.SELECT), "USB-C", "usb-c", " "), ALL, null, List.of())))
                .containsExactly(PropertyDefinitions.PROPERTY_OPTIONS_INVALID,
                        PropertyDefinitions.PROPERTY_OPTIONS_INVALID);

        final SavePropertyDefinitionDTO select = withOptions(save("Dock", PropertyType.SELECT),
                "USB-C", "HDMI");
        select.setDefaultValue("vga");
        assertThat(PropertyDefinitions.validate(select, ALL, null, List.of()))
                .extracting(APIErrorDetailDTO::getErrorCode, APIErrorDetailDTO::getSource)
                .containsExactly(org.assertj.core.groups.Tuple.tuple(
                        PropertyDefinitions.PROPERTY_DEFAULT_INVALID, "defaultValue"));

        select.setDefaultValue("hdmi");
        assertThat(PropertyDefinitions.validate(select, ALL, null, List.of())).isEmpty();
    }

    @Test
    void applyStoresOnlySettingsOfTheType() {
        final SavePropertyDefinitionDTO dto = save(" Monitor size ", PropertyType.NUMBER);
        dto.setMin(new BigDecimal("10"));
        dto.setStep(new BigDecimal("0.5"));
        dto.setUnit("inch");
        dto.setMaxLength(5);
        dto.setOptions(List.of(new SelectOptionDTO(null, "x")));
        dto.setDescription(" ");
        final Definition entity = new Definition();

        PropertyDefinitions.apply(dto, entity);

        assertThat(entity.getKey()).isEqualTo("monitor-size");
        assertThat(entity.getName()).isEqualTo("Monitor size");
        assertThat(entity.getDescription()).isNull();
        assertThat(entity.getSettings()).containsExactlyInAnyOrderEntriesOf(
                Map.of("min", 10, "step", 0.5, "unit", "inch"));

        final PropertyDefinitionDTO read = PropertyDefinitions.toDTO(entity);
        assertThat(read.getMin()).isEqualByComparingTo("10");
        assertThat(read.getStep()).isEqualByComparingTo("0.5");
        assertThat(read.getMaxLength()).isNull();
        assertThat(read.getOptions()).isNull();
    }

    @Test
    void applyKeepsKeyAndOptionValuesAndCreatesValuesForNewOptions() {
        final Definition entity = new Definition();
        PropertyDefinitions.apply(withOptions(save("Dock", PropertyType.MULTI_SELECT),
                "USB-C", "HDMI"), entity);
        assertThat(PropertyDefinitions.toDTO(entity).getOptions())
                .extracting(SelectOptionDTO::getValue, SelectOptionDTO::getLabel)
                .containsExactly(org.assertj.core.groups.Tuple.tuple("usb-c", "USB-C"),
                        org.assertj.core.groups.Tuple.tuple("hdmi", "HDMI"));

        final SavePropertyDefinitionDTO update = save("Docking", PropertyType.MULTI_SELECT);
        update.setOptions(List.of(new SelectOptionDTO("hdmi", "HDMI 2.1"),
                new SelectOptionDTO(null, "usb c"), new SelectOptionDTO(null, "USB-C")));
        PropertyDefinitions.apply(update, entity);

        assertThat(entity.getKey()).isEqualTo("dock");
        assertThat(PropertyDefinitions.toDTO(entity).getOptions())
                .extracting(SelectOptionDTO::getValue, SelectOptionDTO::getLabel)
                .containsExactly(org.assertj.core.groups.Tuple.tuple("hdmi", "HDMI 2.1"),
                        org.assertj.core.groups.Tuple.tuple("usb-c", "usb c"),
                        org.assertj.core.groups.Tuple.tuple("usb-c-2", "USB-C"));
    }

    @Test
    void reorderNeedsAllKeysOnce() {
        final Definition a = entity("A", PropertyType.TEXT);
        final Definition b = entity("B", PropertyType.TEXT);

        assertThat(codes(PropertyDefinitions.reorder(List.of(a, b), List.of("b"))))
                .containsExactly(PropertyDefinitions.PROPERTY_ORDER_INVALID);
        assertThat(codes(PropertyDefinitions.reorder(List.of(a, b), List.of("b", "b"))))
                .containsExactly(PropertyDefinitions.PROPERTY_ORDER_INVALID);

        assertThat(PropertyDefinitions.reorder(List.of(a, b), List.of("b", "a"))).isEmpty();
        assertThat(PropertyDefinitions.toDTOs(List.of(a, b)))
                .extracting(PropertyDefinitionDTO::getKey)
                .containsExactly("b", "a");
    }
}
