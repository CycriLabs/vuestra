package com.cycrilabs.vuestra.persons.core.floorplans.control;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.persons.api.floorplans.boundary.DeskBookingSystemService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.CalendarFeedsRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.DeskBookingsRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBooking;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Runs without a signed-in person; nothing here may depend on the current user.
 */
@RequiredArgsConstructor
@RequestScoped
@Transactional
public class DeskBookingSystemServiceImpl implements DeskBookingSystemService {
    private final CalendarFeedsRepository calendarFeedsRepository;
    private final DeskBookingsRepository deskBookingsRepository;
    private final DeskBookingMapper deskBookingMapper;

    @Override
    public List<DeskBookingDTO> readFeedBookings(final String token)
            throws DataNotFoundException {
        final var feed = calendarFeedsRepository.findByTokenHash(CalendarFeedTokens.hash(token))
                .orElseThrow(() -> new DataNotFoundException("No calendar feed found"));
        return deskBookingsRepository.findByPersonFrom(feed.getPerson().getId(), LocalDate.now())
                .stream()
                .map(deskBookingMapper::toDTO)
                .toList();
    }

    @Override
    public List<DeskBookingDTO> claimReminders(final LocalDate date) {
        final List<DeskBooking> bookings = deskBookingsRepository.lockUnreminded(date);
        final LocalDateTime now = LocalDateTime.now();
        bookings.forEach(booking -> booking.setRemindedAt(now));
        deskBookingsRepository.flush();
        return bookings.stream().map(deskBookingMapper::toDTO).toList();
    }
}
