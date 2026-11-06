package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.notifications.api.notifications.boundary.NotificationsService;
import com.cycrilabs.vuestra.notifications.api.notifications.entity.CreateNotificationDTO;
import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationRecipientDTO;
import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.BookingPersonDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.organizations.boundary.OrganizationsService;
import com.cycrilabs.vuestra.persons.api.persons.boundary.PersonsService;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Notifies the person who booked a desk about the booking and its cancellation. Changes made by
 * someone else, e.g. an admin, are announced with the name of that person; the one who made the
 * change is not notified. The notifications are stored in the transaction of the process, so a
 * rolled back change notifies no one.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class DeskBookingNotifications {
    static final String ACTOR = "actor";

    private final NotificationsService notificationsService;
    private final PersonsService personsService;
    private final OrganizationsService organizationsService;

    /**
     * Notifies the booker about a new booking, made by themselves or by the person in
     * {@link DeskBookingDTO#getCreatedBy()}.
     */
    public void bookingCreated(final DeskBookingDTO booking) throws DataNotFoundException {
        final NotificationType type = createdType(booking);
        notify(type, booking, type == NotificationType.DESK_BOOKING_CREATED ? null
                : name(booking.getCreatedBy().firstName(), booking.getCreatedBy().lastName()));
    }

    /**
     * Notifies the booker about the cancellation of their booking.
     *
     * @param actorId
     *         the person who cancelled the booking
     */
    public void bookingCancelled(final DeskBookingDTO booking, final UUID actorId)
            throws DataNotFoundException {
        final NotificationType type = cancelledType(booking, actorId);
        notify(type, booking,
                type == NotificationType.DESK_BOOKING_CANCELLED ? null : actorName(actorId));
    }

    /**
     * Notifies the booker that their booking was removed with its floor plan, unless they deleted
     * the floor plan themselves.
     *
     * @param actorId
     *         the person who deleted the floor plan
     */
    public void bookingRemovedWithFloorPlan(final DeskBookingDTO booking, final UUID actorId)
            throws DataNotFoundException {
        if (notifiesRemoval(booking, actorId)) {
            notify(NotificationType.DESK_BOOKING_REMOVED_WITH_FLOOR_PLAN, booking,
                    actorId == null ? null : actorName(actorId));
        }
    }

    /**
     * {@code DESK_BOOKING_CREATED} for own bookings, {@code DESK_BOOKING_CREATED_BY_OTHER} for
     * bookings made by someone else.
     */
    static NotificationType createdType(final DeskBookingDTO booking) {
        final BookingPersonDTO creator = booking.getCreatedBy();
        return creator == null || isBooker(booking, creator.id())
                ? NotificationType.DESK_BOOKING_CREATED
                : NotificationType.DESK_BOOKING_CREATED_BY_OTHER;
    }

    /**
     * {@code DESK_BOOKING_CANCELLED} if the booker or an unknown person cancelled,
     * {@code DESK_BOOKING_CANCELLED_BY_OTHER} if someone else did.
     */
    static NotificationType cancelledType(final DeskBookingDTO booking, final UUID actorId) {
        return actorId == null || isBooker(booking, actorId)
                ? NotificationType.DESK_BOOKING_CANCELLED
                : NotificationType.DESK_BOOKING_CANCELLED_BY_OTHER;
    }

    /**
     * Whether the booker learns about the removal; not if they deleted the floor plan.
     */
    static boolean notifiesRemoval(final DeskBookingDTO booking, final UUID actorId) {
        return actorId == null || !isBooker(booking, actorId);
    }

    /**
     * The person the request is made by, or {@code null} if unknown.
     */
    public static UUID personId(final AuthenticatedUser user) {
        final String personId = user.getPersonId();
        return personId == null || personId.isBlank() ? null : UUID.fromString(personId);
    }

    private static boolean isBooker(final DeskBookingDTO booking, final UUID personId) {
        return booking.getPerson() != null && personId.equals(booking.getPerson().id());
    }

    private String actorName(final UUID actorId) throws DataNotFoundException {
        final PersonDTO actor = personsService.read(actorId);
        return name(actor.getFirstName(), actor.getLastName());
    }

    private void notify(final NotificationType type, final DeskBookingDTO booking,
            final String actor) throws DataNotFoundException {
        final PersonDTO person = personsService.read(booking.getPerson().id());
        final String organization =
                organizationsService.read(booking.getOrganizationId()).getName();
        notificationsService.enqueue(notification(type, booking, person, organization, actor));
    }

    static CreateNotificationDTO notification(final NotificationType type,
            final DeskBookingDTO booking, final PersonDTO person, final String organization) {
        return notification(type, booking, person, organization, null);
    }

    /**
     * @param actor
     *         name of the person who made the change for the booker, if not the booker
     */
    static CreateNotificationDTO notification(final NotificationType type,
            final DeskBookingDTO booking, final PersonDTO person, final String organization,
            final String actor) {
        final CreateNotificationDTO notification = new CreateNotificationDTO();
        notification.setType(type);
        notification.setRecipient(new NotificationRecipientDTO(person.getId(), person.getEmail(),
                name(person.getFirstName(), person.getLastName())));
        notification.setOrganizationId(booking.getOrganizationId());
        final Map<String, String> params = new HashMap<>(Map.of(
                "organization", organization,
                "floorPlan", booking.getFloorPlanName(),
                "desk", booking.getDeskNumber(),
                "date", booking.getDate().toString(),
                "slot", booking.getSlot().name()));
        if (actor != null) {
            params.put(ACTOR, actor);
        }
        notification.setParams(params);
        return notification;
    }

    private static String name(final String firstName, final String lastName) {
        final String name = Stream.of(firstName, lastName)
                .filter(Objects::nonNull)
                .map(String::strip)
                .filter(part -> !part.isEmpty())
                .collect(Collectors.joining(" "));
        return name.isEmpty() ? null : name;
    }
}
