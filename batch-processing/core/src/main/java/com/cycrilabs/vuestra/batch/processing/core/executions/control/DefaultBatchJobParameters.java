package com.cycrilabs.vuestra.batch.processing.core.executions.control;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;

import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobParameters;

/**
 * Parameters of a running execution, read from its JBeret job parameters, which were validated
 * when it was started and converted to strings by {@code BatchJobParameterValues}: numbers in
 * plain notation, booleans as {@code true}/{@code false}, dates as ISO dates and lists joined by
 * commas.
 */
public class DefaultBatchJobParameters implements BatchJobParameters {
    private final Map<String, String> values;

    public DefaultBatchJobParameters(final Properties properties) {
        final Map<String, String> map = new LinkedHashMap<>();
        if (properties != null) {
            properties.stringPropertyNames()
                    .stream()
                    .filter(name -> !isReserved(name))
                    .forEach(name -> map.put(name, properties.getProperty(name)));
        }
        this.values = Collections.unmodifiableMap(map);
    }

    /**
     * Whether a JBeret job property is set by the batch management instead of being a parameter.
     */
    public static boolean isReserved(final String name) {
        return name.startsWith("_");
    }

    @Override
    public Optional<String> getString(final String key) {
        return Optional.ofNullable(values.get(key)).filter(value -> !value.isBlank());
    }

    @Override
    public Optional<Integer> getInteger(final String key) {
        return getDecimal(key).map(BigDecimal::intValueExact);
    }

    @Override
    public Optional<BigDecimal> getDecimal(final String key) {
        return getString(key).map(BigDecimal::new);
    }

    @Override
    public Optional<Boolean> getBoolean(final String key) {
        return getString(key).map(Boolean::valueOf);
    }

    @Override
    public Optional<LocalDate> getDate(final String key) {
        return getString(key).map(LocalDate::parse);
    }

    @Override
    public List<String> getList(final String key) {
        return getString(key).map(value -> Arrays.asList(value.split(","))).orElse(List.of());
    }

    @Override
    public Map<String, String> asMap() {
        return values;
    }
}
