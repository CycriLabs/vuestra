package com.cycrilabs.vuestra.batch.processing.core.schedules.control;

import java.text.MessageFormat;
import java.text.ParseException;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.TimeZone;

import org.quartz.CronExpression;

import com.cycrilabs.vuestra.batch.processing.api.common.InvalidBatchRequestException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

/**
 * Validates and evaluates the Quartz cron expressions of the schedules.
 */
public final class BatchScheduleCron {
    public static final String CRON_EXPRESSION = "cronExpression";
    public static final String TIME_ZONE = "timeZone";
    /**
     * Length of the cron expression column of the Quartz tables.
     */
    private static final int MAX_CRON_LENGTH = 120;
    /**
     * Length of the time zone column of the Quartz tables.
     */
    private static final int MAX_TIME_ZONE_LENGTH = 80;

    private BatchScheduleCron() {
    }

    /**
     * Checks a cron expression and a time zone.
     *
     * @return one problem per invalid field, with the field as source
     */
    public static List<APIErrorDetailDTO> validate(final String cronExpression,
            final String timeZone) {
        final List<APIErrorDetailDTO> errors = new ArrayList<>();
        if (isBlank(cronExpression)) {
            errors.add(InvalidBatchRequestException.detail(CRON_EXPRESSION,
                    "The cron expression is required."));
        } else if (cronExpression.length() > MAX_CRON_LENGTH) {
            errors.add(InvalidBatchRequestException.detail(CRON_EXPRESSION, MessageFormat.format(
                    "The cron expression must have at most {0} characters.",
                    String.valueOf(MAX_CRON_LENGTH))));
        } else {
            try {
                CronExpression.validateExpression(cronExpression);
            } catch (final ParseException e) {
                errors.add(InvalidBatchRequestException.detail(CRON_EXPRESSION,
                        MessageFormat.format("Invalid cron expression \"{0}\": {1}",
                                cronExpression, e.getMessage())));
            }
        }
        if (isBlank(timeZone)) {
            errors.add(InvalidBatchRequestException.detail(TIME_ZONE,
                    "The time zone is required."));
        } else if (timeZone.length() > MAX_TIME_ZONE_LENGTH || zone(timeZone).isEmpty()) {
            errors.add(InvalidBatchRequestException.detail(TIME_ZONE,
                    MessageFormat.format("Unknown time zone \"{0}\".", timeZone)));
        }
        return errors;
    }

    /**
     * The next times a valid cron expression fires after a point in time, in its time zone.
     *
     * @param count the maximum number of times
     * @return fewer than {@code count} times if the expression stops firing
     */
    public static List<Instant> nextExecutions(final String cronExpression,
            final String timeZone, final Instant after, final int count) {
        final CronExpression expression = parse(cronExpression, timeZone);
        final List<Instant> times = new ArrayList<>();
        Date time = Date.from(after);
        while (times.size() < count) {
            time = expression.getNextValidTimeAfter(time);
            if (time == null) {
                break;
            }
            times.add(time.toInstant());
        }
        return times;
    }

    /**
     * The next time a cron expression fires after a point in time; empty if it never fires again
     * or is invalid.
     */
    public static Optional<Instant> nextExecution(final String cronExpression,
            final String timeZone, final Instant after) {
        if (!validate(cronExpression, timeZone).isEmpty()) {
            return Optional.empty();
        }
        return nextExecutions(cronExpression, timeZone, after, 1).stream().findFirst();
    }

    /**
     * Parses a valid cron expression for its time zone.
     *
     * @throws IllegalArgumentException if the expression or the time zone is invalid
     */
    public static CronExpression parse(final String cronExpression, final String timeZone) {
        try {
            final CronExpression expression = new CronExpression(cronExpression);
            expression.setTimeZone(TimeZone.getTimeZone(ZoneId.of(timeZone)));
            return expression;
        } catch (final ParseException | DateTimeException e) {
            throw new IllegalArgumentException(e.getMessage(), e);
        }
    }

    private static Optional<ZoneId> zone(final String timeZone) {
        try {
            return Optional.of(ZoneId.of(timeZone));
        } catch (final DateTimeException e) {
            return Optional.empty();
        }
    }

    private static boolean isBlank(final String value) {
        return value == null || value.isBlank();
    }
}
