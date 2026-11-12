package com.cycrilabs.vuestra.batch.processing.core.executions.control;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;

import com.cycrilabs.vuestra.batch.processing.api.jobs.boundary.BatchJobParameters;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobParameterType;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobParameterValues;

/**
 * Parameters of a running execution, read from its JBeret job parameters, which were validated
 * when it was started.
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
    public Optional<String> getString(final String name) {
        return Optional.ofNullable(values.get(name)).filter(value -> !value.isBlank());
    }

    @Override
    public Optional<Integer> getInteger(final String name) {
        return getString(name).map(value -> (Integer) convert(BatchJobParameterType.INTEGER,
                value));
    }

    @Override
    public Optional<BigDecimal> getDecimal(final String name) {
        return getString(name).map(value -> (BigDecimal) convert(BatchJobParameterType.DECIMAL,
                value));
    }

    @Override
    public Optional<Boolean> getBoolean(final String name) {
        return getString(name).map(value -> (Boolean) convert(BatchJobParameterType.BOOLEAN,
                value));
    }

    @Override
    public Optional<LocalDate> getDate(final String name) {
        return getString(name).map(value -> (LocalDate) convert(BatchJobParameterType.DATE,
                value));
    }

    @Override
    public Optional<Instant> getDateTime(final String name) {
        return getString(name).map(value -> (Instant) convert(BatchJobParameterType.DATETIME,
                value));
    }

    @Override
    public Map<String, String> asMap() {
        return values;
    }

    private static Object convert(final BatchJobParameterType type, final String value) {
        return BatchJobParameterValues.convert(type, value);
    }
}
