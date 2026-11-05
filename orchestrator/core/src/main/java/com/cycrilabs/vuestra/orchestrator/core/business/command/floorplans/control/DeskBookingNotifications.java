package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control;

import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.notifications.api.notifications.boundary.NotificationsService;
import com.cycrilabs.vuestra.notifications.api.notifications.entity.CreateNotificationDTO;
import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationRecipientDTO;
import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.organizations.boundary.OrganizationsService;
import com.cycrilabs.vuestra.persons.api.persons.boundary.PersonsService;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Notifies the person who booked a desk about the booking and its cancellation. The notifications
 * are stored in the transaction of the process, so a rolled back booking notifies no one.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class DeskBookingNotifications {
    private final NotificationsService notificationsService;
    private final PersonsService personsService;
    private final OrganizationsService organizationsService;

    public void bookingCreated(final DeskBookingDTO booking) throws DataNotFoundException {
        notify(NotificationType.DESK_BOOKING_CREATED, booking);
    }

    public void bookingCancelled(final DeskBookingDTO booking) throws DataNotFoundException {
        notify(NotificationType.DESK_BOOKING_CANCELLED, booking);
    }

    private void notify(final NotificationType type, final DeskBookingDTO booking)
            throws DataNotFoundException {
        final PersonDTO person = personsService.read(booking.getPerson().id());
        final String organization =
                organizationsService.read(booking.getOrganizationId()).getName();
        notificationsService.enqueue(notification(type, booking, person, organization));
    }

    static CreateNotificationDTO notification(final NotificationType type,
            final DeskBookingDTO booking, final PersonDTO person, final String organization) {
        final CreateNotificationDTO notification = new CreateNotificationDTO();
        notification.setType(type);
        notification.setRecipient(new NotificationRecipientDTO(person.getId(), person.getEmail(),
                name(person)));
        notification.setOrganizationId(booking.getOrganizationId());
        notification.setParams(Map.of(
                "organization", organization,
                "floorPlan", booking.getFloorPlanName(),
                "desk", booking.getDeskNumber(),
                "date", booking.getDate().toString(),
                "slot", booking.getSlot().name()));
        return notification;
    }

    private static String name(final PersonDTO person) {
        final String name = Stream.of(person.getFirstName(), person.getLastName())
                .filter(Objects::nonNull)
                .map(String::strip)
                .filter(part -> !part.isEmpty())
                .collect(Collectors.joining(" "));
        return name.isEmpty() ? null : name;
    }
}
