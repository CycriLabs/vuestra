package com.cycrilabs.vuestra.orchestrator.core.business.command.profile;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.persons.api.dashboards.entity.CreateDashboardDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.CreateWidgetDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.UpdateWidgetDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.WidgetDTO;

/**
 * The {@code config} of a widget is free JSON, read and written with JSON-B as by the resources.
 */
class WidgetConfigJsonTest {
    private static final String CONFIG = """
            {"text":"Open issues","whole":10,"decimal":2.5,"yes":true,"no":false,"none":null,\
            "list":[1,"two",null],"object":{"none":null,"list":[{"key":"value"}]}}""";

    @Test
    void readsConfigOfNewWidget() throws Exception {
        final CreateWidgetDTO widget = read("{\"config\":" + CONFIG + "}", CreateWidgetDTO.class);

        assertThat(widget.getConfig()).isEqualTo(config());
    }

    @Test
    void readsConfigOfUpdatedWidget() throws Exception {
        final UpdateWidgetDTO widget = read("{\"config\":" + CONFIG + "}", UpdateWidgetDTO.class);

        assertThat(widget.getConfig()).isEqualTo(config());
    }

    @Test
    void readsConfigOfWidgetsOfNewDashboard() throws Exception {
        final CreateDashboardDTO dashboard = read("{\"widgets\":[{\"config\":" + CONFIG + "}]}",
                CreateDashboardDTO.class);

        assertThat(dashboard.getWidgets()).singleElement()
                .extracting(CreateWidgetDTO::getConfig)
                .isEqualTo(config());
    }

    @Test
    void readsMissingAndEmptyConfig() throws Exception {
        assertThat(read("{}", UpdateWidgetDTO.class).getConfig()).isNull();
        assertThat(read("{\"config\":{}}", UpdateWidgetDTO.class).getConfig()).isEmpty();
    }

    @Test
    void writesConfigWithNullValues() throws Exception {
        final WidgetDTO widget = new WidgetDTO();
        widget.setConfig(config());

        try (final Jsonb jsonb = JsonbBuilder.create()) {
            assertThat(jsonb.toJson(widget)).isEqualTo("{\"config\":" + CONFIG + "}");
        }
    }

    private static <T> T read(final String json, final Class<T> type) throws Exception {
        try (final Jsonb jsonb = JsonbBuilder.create()) {
            return jsonb.fromJson(json, type);
        }
    }

    private static Map<String, Object> config() {
        final Map<String, Object> object = new LinkedHashMap<>();
        object.put("none", null);
        object.put("list", List.of(Map.of("key", "value")));
        final Map<String, Object> config = new LinkedHashMap<>();
        config.put("text", "Open issues");
        config.put("whole", BigDecimal.valueOf(10));
        config.put("decimal", new BigDecimal("2.5"));
        config.put("yes", true);
        config.put("no", false);
        config.put("none", null);
        config.put("list", Arrays.asList(BigDecimal.ONE, "two", null));
        config.put("object", object);
        return config;
    }
}
