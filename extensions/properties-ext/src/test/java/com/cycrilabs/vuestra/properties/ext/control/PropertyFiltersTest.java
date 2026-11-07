package com.cycrilabs.vuestra.properties.ext.control;

import static com.cycrilabs.vuestra.properties.ext.control.PropertyTestData.definition;
import static com.cycrilabs.vuestra.properties.ext.control.PropertyTestData.number;
import static com.cycrilabs.vuestra.properties.ext.control.PropertyTestData.select;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionDTO;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyType;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

class PropertyFiltersTest {
    private static final List<PropertyDefinitionDTO> DEFINITIONS = List.of(
            definition("monitor", PropertyType.CHECKBOX),
            number("size", null, null),
            definition("since", PropertyType.DATE),
            definition("note", PropertyType.TEXT),
            select("zone", PropertyType.SELECT, "quiet", "team", "open"),
            select("dock", PropertyType.MULTI_SELECT, "usb-c", "hdmi"));

    private static boolean matches(final Map<String, String> filter,
            final Map<String, ?> values) {
        final PropertyFilters filters = PropertyFilters.parse(DEFINITIONS, filter);
        assertThat(filters.errors()).isEmpty();
        return filters.matches(values);
    }

    @Test
    void checkbox() {
        assertThat(matches(Map.of("prop.monitor", "true"), Map.of("monitor", true))).isTrue();
        assertThat(matches(Map.of("prop.monitor", "true"), Map.of())).isFalse();
        assertThat(matches(Map.of("prop.monitor", "false"), Map.of())).isTrue();
    }

    @Test
    void numberAndDateRanges() {
        assertThat(matches(Map.of("prop.size", "24.."), Map.of("size", 27))).isTrue();
        assertThat(matches(Map.of("prop.size", "..24"), Map.of("size", 27))).isFalse();
        assertThat(matches(Map.of("prop.size", "24..27"), Map.of("size", 27.0))).isTrue();
        assertThat(matches(Map.of("prop.size", "27"), Map.of("size", 27))).isTrue();
        assertThat(matches(Map.of("prop.size", "24.."), Map.of())).isFalse();
        assertThat(matches(Map.of("prop.since", "2026-01-01.."), Map.of("since", "2026-11-07")))
                .isTrue();
        assertThat(matches(Map.of("prop.since", "..2025-12-31"), Map.of("since", "2026-11-07")))
                .isFalse();
    }

    @Test
    void selectionsAndTexts() {
        assertThat(matches(Map.of("prop.zone", "quiet, team"), Map.of("zone", "team"))).isTrue();
        assertThat(matches(Map.of("prop.zone", "quiet"), Map.of("zone", "open"))).isFalse();
        assertThat(matches(Map.of("prop.dock", "hdmi"), Map.of("dock", List.of("usb-c", "hdmi"))))
                .isTrue();
        assertThat(matches(Map.of("prop.dock", "hdmi"), Map.of("dock", List.of("usb-c"))))
                .isFalse();
        assertThat(matches(Map.of("prop.note", "WINDOW"), Map.of("note", "By the window")))
                .isTrue();
    }

    @Test
    void combinesFiltersAndIgnoresOtherParameters() {
        final Map<String, String> filter = Map.of("prop.monitor", "true", "prop.zone", "quiet",
                "prop.unknown", "x", "date", "2026-11-07", "prop.note", " ");

        assertThat(matches(filter, Map.of("monitor", true, "zone", "quiet"))).isTrue();
        assertThat(matches(filter, Map.of("monitor", true, "zone", "open"))).isFalse();
        assertThat(PropertyFilters.parse(DEFINITIONS, Map.of("date", "x")).isEmpty()).isTrue();
    }

    @Test
    void reportsInvalidFilters() {
        assertThat(PropertyFilters.parse(DEFINITIONS, Map.of("prop.size", "big",
                        "prop.monitor", "yes", "prop.since", "today..")).errors())
                .extracting(APIErrorDetailDTO::getErrorCode)
                .containsOnly(PropertyFilters.PROPERTY_FILTER_INVALID)
                .hasSize(3);
    }
}
