package com.cycrilabs.vuestra.batch.processing.api.jobs.entity;

/**
 * Data type of a batch job parameter. Values are passed as strings: integers and decimals in plain
 * notation ({@code 42}, {@code 12.5}), booleans as {@code true}/{@code false}, dates as ISO 8601
 * local date ({@code 2026-11-12}) and date-times as ISO 8601 instant ({@code 2026-11-12T08:00:00Z}).
 */
public enum BatchJobParameterType {
    STRING,
    INTEGER,
    DECIMAL,
    BOOLEAN,
    DATE,
    DATETIME
}
