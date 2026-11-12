package com.cycrilabs.vuestra.batch.processing.api.jobs.boundary;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

/**
 * The validated parameters of an execution, with the defaults of the job applied. Accessors
 * return an empty optional if a parameter has no value.
 */
public interface BatchJobParameters {
    Optional<String> getString(String name);

    Optional<Integer> getInteger(String name);

    Optional<BigDecimal> getDecimal(String name);

    Optional<Boolean> getBoolean(String name);

    Optional<LocalDate> getDate(String name);

    Optional<Instant> getDateTime(String name);

    /**
     * All parameters in their string format.
     */
    Map<String, String> asMap();
}
