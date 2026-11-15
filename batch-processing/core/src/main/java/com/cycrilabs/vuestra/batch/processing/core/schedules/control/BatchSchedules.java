package com.cycrilabs.vuestra.batch.processing.core.schedules.control;

import java.util.Map;
import java.util.stream.Collectors;

import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobParameterDefinition;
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
     * The parameters a schedule starts its job with: its values for the parameters that can be
     * set in schedules and the defaults of all others.
     *
     * @throws InvalidBatchJobParametersException if a value is invalid or a required parameter
     *         has no value
     */
    public static Map<String, String> resolveParameters(final BatchJobDefinition job,
            final Map<String, String> values) {
        return BatchJobParameterValues.resolve(job, values,
                BatchJobParameterDefinition::isSchedulable, SCHEDULES);
    }

    /**
     * The values a schedule stores: the normalized given values, without blank ones, so that
     * the defaults apply when it fires.
     *
     * @throws InvalidBatchJobParametersException if the values are invalid
     */
    public static Map<String, String> storedParameters(final BatchJobDefinition job,
            final Map<String, String> values) {
        final Map<String, String> resolved = resolveParameters(job, values);
        if (values == null) {
            return Map.of();
        }
        return resolved.entrySet()
                .stream()
                .filter(entry -> values.get(entry.getKey()) != null
                        && !values.get(entry.getKey()).isBlank())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
}
