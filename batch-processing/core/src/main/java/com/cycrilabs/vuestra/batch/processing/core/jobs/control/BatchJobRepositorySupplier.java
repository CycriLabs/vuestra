package com.cycrilabs.vuestra.batch.processing.core.jobs.control;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Properties;

import jakarta.inject.Singleton;

import org.jberet.repository.JdbcRepository;
import org.jberet.repository.JobRepository;

import io.quarkiverse.jberet.runtime.JobRepositorySupplier;
import io.quarkus.agroal.runtime.AgroalDataSourceUtil;
import io.quarkus.arc.Unremovable;

/**
 * JBeret's job repository in the batch-processing schema, selected by
 * {@code quarkus.jberet.repository.type=batch-processing}.
 * <p>
 * JBeret creates its repository while the application starts, before Flyway migrates. Its JDBC
 * repository then creates its tables if they are missing, which fails on a new database, where
 * their schema does not exist yet. The tables are created by Flyway instead
 * ({@code db/migration/batch-processing}), so the JDBC repository is created on its first use,
 * after the start, when Flyway has migrated.
 */
@Unremovable
@Singleton
public class BatchJobRepositorySupplier implements JobRepositorySupplier {
    public static final String TYPE = "batch-processing";
    private static final String DATASOURCE = "batch-processing";

    @Override
    public String getName() {
        return TYPE;
    }

    @Override
    public JobRepository get() {
        return (JobRepository) Proxy.newProxyInstance(JobRepository.class.getClassLoader(),
                new Class<?>[] { JobRepository.class }, new FirstUse());
    }

    /**
     * Creates the JDBC repository when the first method is called and delegates to it.
     */
    private static final class FirstUse implements InvocationHandler {
        private JobRepository repository;

        @Override
        public Object invoke(final Object proxy, final Method method, final Object[] args)
                throws Throwable {
            try {
                return method.invoke(repository(), args);
            } catch (final InvocationTargetException e) {
                throw e.getCause();
            }
        }

        private synchronized JobRepository repository() {
            if (repository == null) {
                repository = new JdbcRepository(AgroalDataSourceUtil.dataSourceIfActive(DATASOURCE)
                        .orElseThrow(() -> new IllegalStateException(
                                "The datasource " + DATASOURCE + " is not active.")),
                        new Properties());
            }
            return repository;
        }
    }
}
