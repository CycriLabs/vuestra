package com.cycrilabs.vuestra.batch.processing.core.jobs.control;

import java.text.MessageFormat;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import jakarta.batch.operations.JobOperator;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.inject.Instance;

import org.jberet.job.model.Job;
import org.jberet.job.model.JobBuilder;
import org.jberet.job.model.StepBuilder;
import org.jberet.operations.AbstractJobOperator;
import org.jberet.repository.ApplicationAndJobName;

import io.quarkus.logging.Log;
import io.quarkus.runtime.StartupEvent;

import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJob;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;

/**
 * The jobs of the batch catalog: every {@link BatchJob} bean. At startup, each job is checked and
 * registered with JBeret as a job with a single step that runs the job through the
 * {@value #BATCHLET} batchlet; the job name is the JBeret job name.
 */
@ApplicationScoped
public class BatchJobRegistry {
    /**
     * Name of the batchlet bean that runs a {@link BatchJob}.
     */
    public static final String BATCHLET = "batchJobBatchlet";
    /**
     * Name of the single step of a catalog job.
     */
    public static final String STEP = "execute";

    private final Instance<BatchJob> beans;
    private final JobOperator jobOperator;
    /**
     * The registered jobs by name, {@code null} until they are registered.
     */
    private Map<String, Entry> jobs;

    public BatchJobRegistry(final Instance<BatchJob> beans, final JobOperator jobOperator) {
        this.beans = beans;
        this.jobOperator = jobOperator;
    }

    void register(@Observes final StartupEvent event) {
        jobs();
    }

    /**
     * The registered jobs; registers them on first use. That is at startup, unless a Quartz
     * trigger fires before, since Quartz starts first.
     */
    private synchronized Map<String, Entry> jobs() {
        if (jobs == null) {
            jobs = registerJobs();
        }
        return jobs;
    }

    private Map<String, Entry> registerJobs() {
        final Map<String, Entry> registered = new TreeMap<>();
        final AbstractJobOperator operator = (AbstractJobOperator) jobOperator;
        final String applicationName = operator.getBatchEnvironment().getApplicationName();
        for (final BatchJob bean : beans) {
            final BatchJobDefinition definition = bean.definition();
            final List<String> errors = BatchJobParameterValues.check(definition);
            if (!errors.isEmpty()) {
                throw new IllegalStateException(MessageFormat.format(
                        "Batch job \"{0}\" is invalid: {1}", definition.getJobName(),
                        String.join(" ", errors)));
            }
            for (int i = 0; i < definition.getParameters().size(); i++) {
                definition.getParameters().get(i).setPosition(i);
            }
            if (registered.containsKey(definition.getJobName())) {
                throw new IllegalStateException(MessageFormat.format(
                        "Batch job \"{0}\" is defined twice.", definition.getJobName()));
            }
            final Job job = createJob(definition.getJobName());
            // Lets JBeret find the definition when an execution is restarted after a restart of
            // the application, since the JDBC repository does not store job definitions.
            operator.getJobRepository()
                    .addJob(new ApplicationAndJobName(applicationName, job.getId()), job);
            registered.put(definition.getJobName(), new Entry(bean, definition, job));
        }
        Log.infof("Registered %d batch jobs: %s", Integer.valueOf(registered.size()),
                registered.keySet());
        return registered;
    }

    /**
     * All jobs, sorted by display name.
     */
    public List<BatchJobDefinition> definitions() {
        return jobs().values()
                .stream()
                .map(Entry::definition)
                .sorted(Comparator.comparing(BatchJobDefinition::getDisplayName,
                        String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public Optional<BatchJobDefinition> findDefinition(final String jobName) {
        return Optional.ofNullable(jobs().get(jobName)).map(Entry::definition);
    }

    public Optional<BatchJob> findJob(final String jobName) {
        return Optional.ofNullable(jobs().get(jobName)).map(Entry::bean);
    }

    /**
     * The JBeret job of a catalog job, to start it with
     * {@link AbstractJobOperator#start(Job, java.util.Properties, String)}.
     */
    public Optional<Job> findJBeretJob(final String jobName) {
        return Optional.ofNullable(jobs().get(jobName)).map(Entry::job);
    }

    public Collection<String> jobNames() {
        return jobs().keySet();
    }

    private static Job createJob(final String jobName) {
        return new JobBuilder(jobName)
                .restartable(true)
                .step(new StepBuilder(STEP).batchlet(BATCHLET).build())
                .build();
    }

    private record Entry(BatchJob bean, BatchJobDefinition definition, Job job) {
    }
}
