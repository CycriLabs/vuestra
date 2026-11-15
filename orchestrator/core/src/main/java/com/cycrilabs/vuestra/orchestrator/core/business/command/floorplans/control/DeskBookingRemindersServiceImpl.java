package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.boundary.DeskBookingRemindersService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.entity.DeskBookingRemindersDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.DeskBookingSystemService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.logging.Log;

@ApplicationScoped
public class DeskBookingRemindersServiceImpl implements DeskBookingRemindersService {
    private final DeskBookingSystemService deskBookingSystemService;
    private final DeskBookingNotifications deskBookingNotifications;
    private final ZoneId zone;

    public DeskBookingRemindersServiceImpl(final DeskBookingSystemService deskBookingSystemService,
            final DeskBookingNotifications deskBookingNotifications,
            @ConfigProperty(name = "vuestra.orchestrator.desk-booking.reminder.time-zone",
                    defaultValue = "Europe/Berlin") final ZoneId zone) {
        this.deskBookingSystemService = deskBookingSystemService;
        this.deskBookingNotifications = deskBookingNotifications;
        this.zone = zone;
    }

    @Override
    @Transactional
    public DeskBookingRemindersDTO remind() {
        final LocalDate tomorrow = LocalDate.now(zone).plusDays(1);
        final List<DeskBookingDTO> bookings = deskBookingSystemService.claimReminders(tomorrow);
        final DeskBookingRemindersDTO result = new DeskBookingRemindersDTO();
        result.setDate(tomorrow);
        result.setBookings(bookings.size());
        int reminded = 0;
        for (final DeskBookingDTO booking : bookings) {
            try {
                deskBookingNotifications.bookingReminder(booking);
                reminded++;
            } catch (final DataNotFoundException e) {
                // the booker or the organization is gone; the booking is not reminded again
                Log.warnf(e, "Could not remind of desk booking %s", booking.getId());
                result.getFailures()
                        .add(new DeskBookingRemindersDTO.Failure(booking.getId(), e.getMessage()));
            }
        }
        result.setReminded(reminded);
        if (reminded > 0) {
            Log.infof("Reminded of %d desk booking(s) on %s", Integer.valueOf(reminded),
                    tomorrow);
        }
        return result;
    }
}
