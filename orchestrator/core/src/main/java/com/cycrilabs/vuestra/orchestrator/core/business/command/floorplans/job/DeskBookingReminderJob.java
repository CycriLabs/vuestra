package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.job;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.control.ActivateRequestContext;
import jakarta.transaction.Transactional;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.DeskBookingNotifications;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.DeskBookingSystemService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.logging.Log;
import io.quarkus.scheduler.Scheduled;

/**
 * Reminds bookers the day before their booking. Claiming the bookings and enqueueing the
 * notifications run in one transaction, and parallel claims skip locked bookings, so each
 * reminder is enqueued once, also with several instances.
 */
@ApplicationScoped
public class DeskBookingReminderJob {
    private final DeskBookingSystemService deskBookingSystemService;
    private final DeskBookingNotifications deskBookingNotifications;
    private final ZoneId zone;

    public DeskBookingReminderJob(final DeskBookingSystemService deskBookingSystemService,
            final DeskBookingNotifications deskBookingNotifications,
            @ConfigProperty(name = "vuestra.orchestrator.desk-booking.reminder.time-zone",
                    defaultValue = "Europe/Berlin") final ZoneId zone) {
        this.deskBookingSystemService = deskBookingSystemService;
        this.deskBookingNotifications = deskBookingNotifications;
        this.zone = zone;
    }

    @ActivateRequestContext
    @Transactional
    @Scheduled(identity = "desk-booking-reminders",
            cron = "${vuestra.orchestrator.desk-booking.reminder.cron:0 0 17 * * ?}",
            timeZone = "${vuestra.orchestrator.desk-booking.reminder.time-zone:Europe/Berlin}",
            concurrentExecution = Scheduled.ConcurrentExecution.SKIP,
            executeWith = Scheduled.SIMPLE)
    void remind() {
        final LocalDate tomorrow = LocalDate.now(zone).plusDays(1);
        final List<DeskBookingDTO> bookings = deskBookingSystemService.claimReminders(tomorrow);
        int reminded = 0;
        for (final DeskBookingDTO booking : bookings) {
            try {
                deskBookingNotifications.bookingReminder(booking);
                reminded++;
            } catch (final DataNotFoundException e) {
                // the booker or the organization is gone; the booking is not reminded again
                Log.warnf(e, "Could not remind of desk booking %s", booking.getId());
            }
        }
        if (reminded > 0) {
            Log.infof("Reminded of %d desk booking(s) on %s", Integer.valueOf(reminded),
                    tomorrow);
        }
    }
}
