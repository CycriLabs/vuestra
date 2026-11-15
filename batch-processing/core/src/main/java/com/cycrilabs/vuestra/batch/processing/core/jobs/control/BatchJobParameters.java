package com.cycrilabs.vuestra.batch.processing.core.jobs.control;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The validated parameters of an execution, with the defaults of the job applied, read by their
 * key. Accessors return an empty optional (or list) if a parameter has no value.
 */
public interface BatchJobParameters {
    Optional<String> getString(String key);

    Optional<Integer> getInteger(String key);

    Optional<BigDecimal> getDecimal(String key);

    Optional<Boolean> getBoolean(String key);

    Optional<LocalDate> getDate(String key);

    /**
     * The option values of a {@code MULTI_SELECT} parameter.
     */
    List<String> getList(String key);

    /**
     * All parameters in their string format; lists are joined by commas.
     */
    Map<String, String> asMap();
}
