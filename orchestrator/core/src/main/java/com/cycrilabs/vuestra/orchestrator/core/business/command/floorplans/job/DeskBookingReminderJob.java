package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.job;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJob;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobContext;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefaultSchedule;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.DeskBookingNotifications;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.DeskBookingSystemService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.logging.Log;

/**
 * Batch job that reminds bookers the day before their booking, "tomorrow" being taken in the
 * configured time zone. Claiming the bookings and enqueueing the notifications run in one
 * transaction, and parallel claims skip locked bookings, so each reminder is enqueued once. The
 * default schedule comes from the configured cron expression and time zone.
 */
@ApplicationScoped
public class DeskBookingReminderJob implements BatchJob {
    public static final String JOB_NAME = "desk-booking-reminders";
    private static final String DEFAULT_CRON = "0 0 17 * * ?";

    private final DeskBookingSystemService deskBookingSystemService;
    private final DeskBookingNotifications deskBookingNotifications;
    private final ZoneId zone;
    private final String cron;

    public DeskBookingReminderJob(final DeskBookingSystemService deskBookingSystemService,
            final DeskBookingNotifications deskBookingNotifications,
            @ConfigProperty(name = "vuestra.orchestrator.desk-booking.reminder.time-zone",
                    defaultValue = "Europe/Berlin") final ZoneId zone,
            @ConfigProperty(name = "vuestra.orchestrator.desk-booking.reminder.cron",
                    defaultValue = DEFAULT_CRON) final String cron) {
        this.deskBookingSystemService = deskBookingSystemService;
        this.deskBookingNotifications = deskBookingNotifications;
        this.zone = zone;
        this.cron = cron;
    }

    @Override
    public BatchJobDefinition definition() {
        return BatchJobDefinition.builder()
                .jobName(JOB_NAME)
                .displayName("Desk booking reminders")
                .description("Notifies the bookers of the desks booked for tomorrow.")
                .defaultSchedule(BatchJobDefaultSchedule.of(cron, DEFAULT_CRON, zone.getId()))
                .build();
    }

    @Override
    @Transactional
    public void execute(final BatchJobContext context) {
        final LocalDate tomorrow = LocalDate.now(zone).plusDays(1);
        final List<DeskBookingDTO> bookings = deskBookingSystemService.claimReminders(tomorrow);
        context.addFetched(bookings.size());
        int reminded = 0;
        for (final DeskBookingDTO booking : bookings) {
            try {
                deskBookingNotifications.bookingReminder(booking);
                reminded++;
            } catch (final DataNotFoundException e) {
                // the booker or the organization is gone; the booking is not reminded again
                Log.warnf(e, "Could not remind of desk booking %s", booking.getId());
                context.addFailed("desk booking " + booking.getId(), e.getMessage());
            }
        }
        context.addProcessed(reminded);
        if (reminded > 0) {
            Log.infof("Reminded of %d desk booking(s) on %s", Integer.valueOf(reminded),
                    tomorrow);
        }
    }
}
