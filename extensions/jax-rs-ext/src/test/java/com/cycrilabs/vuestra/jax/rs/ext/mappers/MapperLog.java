package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * Records what the exception mappers write to the log.
 */
final class MapperLog extends Handler implements AutoCloseable {
    private final Logger logger = Logger.getLogger(AbstractExceptionMapper.class.getName());
    private final List<Throwable> exceptions = new ArrayList<>();

    MapperLog() {
        logger.addHandler(this);
    }

    /**
     * The exceptions that were logged with their stack trace.
     */
    List<Throwable> exceptions() {
        return List.copyOf(exceptions);
    }

    @Override
    public void publish(final LogRecord logRecord) {
        if (logRecord.getThrown() != null) {
            exceptions.add(logRecord.getThrown());
        }
    }

    @Override
    public void flush() {
        // nothing is buffered
    }

    @Override
    public void close() {
        logger.removeHandler(this);
    }
}
