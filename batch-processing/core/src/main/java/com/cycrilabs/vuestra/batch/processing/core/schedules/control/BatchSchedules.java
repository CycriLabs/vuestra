package com.cycrilabs.vuestra.batch.processing.core.schedules.control;

import java.util.LinkedHashMap;
import java.util.Map;

import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobParameterDTO;
import com.cycrilabs.vuestra.properties.ext.control.PropertyValues;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.InvalidBatchJobParametersException;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobParameterValues;

/**
 * Rules of the parameters of schedules.
 */
public final class BatchSchedules {
    private static final String SCHEDULES = "schedules";

    private BatchSchedules() {
    }

    /**
     * The job parameters a schedule starts its job with: its values for the parameters that can
     * be set in schedules and the defaults of all others, as strings for JBeret.
     *
     * @throws InvalidBatchJobParametersException if a value is invalid or a required parameter
     *         has no value
     */
    public static Map<String, String> resolveParameters(final BatchJobDefinition job,
            final Map<String, ?> values) {
        return BatchJobParameterValues.toJobParameters(resolve(job, values));
    }

    /**
     * The values a schedule stores: the normalized given values, without empty ones, so that
     * the defaults apply when it fires.
     *
     * @throws InvalidBatchJobParametersException if the values are invalid
     */
    public static Map<String, Object> storedParameters(final BatchJobDefinition job,
            final Map<String, ?> values) {
        final Map<String, Object> resolved = resolve(job, values);
        final Map<String, Object> stored = new LinkedHashMap<>();
        if (values != null) {
            resolved.forEach((key, value) -> {
                if (!PropertyValues.isEmpty(values.get(key))) {
                    stored.put(key, value);
                }
            });
        }
        return stored;
    }

    private static Map<String, Object> resolve(final BatchJobDefinition job,
            final Map<String, ?> values) {
        return BatchJobParameterValues.resolve(job, values, BatchJobParameterDTO::isSchedulable,
                SCHEDULES);
    }
}
