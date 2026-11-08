package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.notifications.api.notifications.boundary.NotificationsService;
import com.cycrilabs.vuestra.notifications.api.notifications.entity.CreateNotificationDTO;
import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationAttachmentDTO;
import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationRecipientDTO;
import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationType;
import com.cycrilabs.vuestra.orchestrator.core.business.query.floorplans.control.DeskBookingCalendars;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.BookingPersonDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingChangeDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSeriesDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.api.organizations.boundary.OrganizationsService;
import com.cycrilabs.vuestra.persons.api.persons.boundary.PersonsService;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Notifies the person who booked a desk about the booking, its changes and its cancellation.
 * Changes made by someone else, e.g. an admin, are announced with the name of that person; the
 * one who made the change is not notified. The notifications are stored in the transaction of the
 * process, so a rolled back change notifies no one.
 * <p>
 * Emails carry the booking as calendar event: an invitation for new and changed bookings and a
 * cancellation for cancelled ones. A series is one recurring event, which is sent again whenever
 * its occurrences change.
 * <p>
 * Attendees of meeting room bookings are invited when they are added, informed about changes of
 * the room, date, time or title, and about the cancellation when the booking is cancelled or they
 * are removed. The person who made the change is not notified.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class DeskBookingNotifications {
    static final String ACTOR = "actor";
    static final String ORGANIZER = "organizer";
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final NotificationsService notificationsService;
    private final PersonsService personsService;
    private final OrganizationsService organizationsService;
    private final DeskBookingCalendars calendars;

    /**
     * Notifies the booker about a new booking, made by themselves or by the person in
     * {@link DeskBookingDTO#getCreatedBy()}.
     */
    public void bookingCreated(final DeskBookingDTO booking) throws DataNotFoundException {
        final NotificationType type = createdType(booking);
        final Recipient recipient = recipient(booking.getPerson().id(),
                booking.getOrganizationId());
        enqueue(notification(type, booking, recipient.person(), recipient.organization(),
                        type == NotificationType.DESK_BOOKING_CREATED ? null
                                : name(booking.getCreatedBy().firstName(),
                                        booking.getCreatedBy().lastName())),
                calendars.bookingAttachment(booking, recipient.organization(), false,
                        recipient.address()));
        notifyAttendees(NotificationType.ROOM_BOOKING_INVITATION, booking, null,
                attendees(booking), creatorId(booking), recipient.organization());
    }

    /**
     * Notifies the booker about the cancellation of their booking.
     *
     * @param actorId
     *         the person who cancelled the booking
     */
    public void bookingCancelled(final DeskBookingDTO booking, final UUID actorId)
            throws DataNotFoundException {
        bookingCancelled(booking, actorId, null);
    }

    /**
     * Notifies the booker about the cancellation of their booking; the calendar event of an
     * occurrence is the series without the cancelled date.
     *
     * @param actorId
     *         the person who cancelled the booking
     * @param series
     *         the series of the booking after the cancellation, if it was an occurrence
     */
    public void bookingCancelled(final DeskBookingDTO booking, final UUID actorId,
            final DeskBookingSeriesDTO series) throws DataNotFoundException {
        final NotificationType type = cancelledType(booking, actorId);
        final Recipient recipient = recipient(booking.getPerson().id(),
                booking.getOrganizationId());
        enqueue(notification(type, booking, recipient.person(), recipient.organization(),
                        type == NotificationType.DESK_BOOKING_CANCELLED ? null
                                : actorName(actorId)),
                series == null
                        ? calendars.bookingAttachment(booking, recipient.organization(), true,
                                recipient.address())
                        : seriesAttachment(series, recipient));
        notifyAttendees(NotificationType.ROOM_BOOKING_INVITATION_CANCELLED, booking, null,
                attendees(booking), actorId, recipient.organization());
    }

    /**
     * Notifies the booker about a booking moved to another desk, date or slot.
     *
     * @param actorId
     *         the person who changed the booking
     * @param previousSeries
     *         the series the booking was an occurrence of before, after the change; it is sent
     *         without the moved date
     */
    public void bookingChanged(final DeskBookingChangeDTO change, final UUID actorId,
            final DeskBookingSeriesDTO previousSeries) throws DataNotFoundException {
        final DeskBookingDTO booking = change.after();
        final NotificationType type = changedType(booking, actorId);
        final Recipient recipient = recipient(booking.getPerson().id(),
                booking.getOrganizationId());
        final CreateNotificationDTO notification = notification(type, booking,
                recipient.person(), recipient.organization(),
                type == NotificationType.DESK_BOOKING_CHANGED ? null : actorName(actorId));
        notification.getParams().putAll(previousParams(change.before()));
        final List<NotificationAttachmentDTO> attachments = new ArrayList<>(List.of(
                calendars.bookingAttachment(booking, recipient.organization(), false,
                        recipient.address())));
        if (previousSeries != null) {
            attachments.add(seriesAttachment(previousSeries, recipient));
        }
        enqueue(notification, attachments.toArray(NotificationAttachmentDTO[]::new));
        attendeesChanged(change, actorId, recipient.organization());
    }

    /**
     * Invites added attendees, informs removed ones about the cancellation and kept ones about a
     * changed room, date, time or title.
     */
    private void attendeesChanged(final DeskBookingChangeDTO change, final UUID actorId,
            final String organization) throws DataNotFoundException {
        final DeskBookingDTO before = change.before();
        final DeskBookingDTO after = change.after();
        final Map<UUID, BookingPersonDTO> previous = attendees(before);
        final Map<UUID, BookingPersonDTO> current = attendees(after);
        final Map<UUID, BookingPersonDTO> added = new LinkedHashMap<>(current);
        added.keySet().removeAll(previous.keySet());
        final Map<UUID, BookingPersonDTO> removed = new LinkedHashMap<>(previous);
        removed.keySet().removeAll(current.keySet());
        final Map<UUID, BookingPersonDTO> kept = new LinkedHashMap<>(current);
        kept.keySet().retainAll(previous.keySet());
        notifyAttendees(NotificationType.ROOM_BOOKING_INVITATION, after, null, added, actorId,
                organization);
        notifyAttendees(NotificationType.ROOM_BOOKING_INVITATION_CANCELLED, before, null, removed,
                actorId, organization);
        if (meetingChanged(before, after)) {
            notifyAttendees(NotificationType.ROOM_BOOKING_INVITATION_CHANGED, after, before, kept,
                    actorId, organization);
        }
    }

    /**
     * Notifies the booker about a new series, made by themselves or by the person in
     * {@link DeskBookingSeriesDTO#getCreatedBy()}.
     */
    public void seriesCreated(final DeskBookingSeriesDTO series) throws DataNotFoundException {
        final BookingPersonDTO creator = series.getCreatedBy();
        final boolean own = creator == null || creator.id().equals(series.getPerson().id());
        final NotificationType type = own ? NotificationType.DESK_BOOKING_SERIES_CREATED
                : NotificationType.DESK_BOOKING_SERIES_CREATED_BY_OTHER;
        final Recipient recipient = recipient(series.getPerson().id(),
                series.getOrganizationId());
        final CreateNotificationDTO notification = seriesNotification(type, series,
                recipient.person(), recipient.organization(),
                own ? null : name(creator.firstName(), creator.lastName()));
        notification.getParams().put("bookedCount", String.valueOf(
                series.getOccurrences() == null ? 0 : series.getOccurrences().size()));
        notification.getParams().put("skippedDates", series.getSkipped() == null ? ""
                : series.getSkipped().stream()
                        .map(occurrence -> occurrence.date().toString())
                        .collect(Collectors.joining(",")));
        enqueue(notification, seriesAttachment(series, recipient));
    }

    /**
     * Notifies the booker about cancelled upcoming occurrences of a series; nothing if none was
     * cancelled.
     *
     * @param series
     *         the series after the cancellation
     * @param cancelled
     *         the cancelled occurrences
     * @param actorId
     *         the person who cancelled the occurrences
     */
    public void seriesCancelled(final DeskBookingSeriesDTO series,
            final List<DeskBookingDTO> cancelled, final UUID actorId)
            throws DataNotFoundException {
        if (cancelled.isEmpty()) {
            return;
        }
        final boolean own = actorId == null || actorId.equals(series.getPerson().id());
        final NotificationType type = own ? NotificationType.DESK_BOOKING_SERIES_CANCELLED
                : NotificationType.DESK_BOOKING_SERIES_CANCELLED_BY_OTHER;
        final Recipient recipient = recipient(series.getPerson().id(),
                series.getOrganizationId());
        final CreateNotificationDTO notification = seriesNotification(type, series,
                recipient.person(), recipient.organization(), own ? null : actorName(actorId));
        notification.getParams().put("cancelledCount", String.valueOf(cancelled.size()));
        enqueue(notification, seriesAttachment(series, recipient));
    }

    /**
     * Reminds the booker of a booking.
     */
    public void bookingReminder(final DeskBookingDTO booking) throws DataNotFoundException {
        // reminders run without a signed-in person, so the organization name comes from the
        // booking instead of reading the organization
        final Recipient recipient = new Recipient(personsService.read(booking.getPerson().id()),
                booking.getOrganizationName());
        enqueue(notification(NotificationType.DESK_BOOKING_REMINDER, booking, recipient.person(),
                recipient.organization(), null));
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
            final Recipient recipient = recipient(booking.getPerson().id(),
                    booking.getOrganizationId());
            final CreateNotificationDTO notification = notification(
                    NotificationType.DESK_BOOKING_REMOVED_WITH_FLOOR_PLAN, booking,
                    recipient.person(), recipient.organization(),
                    actorId == null ? null : actorName(actorId));
            // occurrences of a series are deleted with it, the series event cannot be rebuilt
            if (booking.getSeriesId() == null) {
                enqueue(notification, calendars.bookingAttachment(booking,
                        recipient.organization(), true, recipient.address()));
            } else {
                enqueue(notification);
            }
        }
        if (!attendees(booking).isEmpty()) {
            notifyAttendees(NotificationType.ROOM_BOOKING_INVITATION_CANCELLED, booking, null,
                    attendees(booking), actorId,
                    organizationsService.read(booking.getOrganizationId()).getName());
        }
    }

    /**
     * Notifies the attendees about the booking with the booker as organizer, except the booker
     * and the person who made the change.
     *
     * @param before
     *         the booking before a change, for {@code ROOM_BOOKING_INVITATION_CHANGED}
     */
    private void notifyAttendees(final NotificationType type, final DeskBookingDTO booking,
            final DeskBookingDTO before, final Map<UUID, BookingPersonDTO> attendees,
            final UUID actorId, final String organization) throws DataNotFoundException {
        final boolean cancelled = type == NotificationType.ROOM_BOOKING_INVITATION_CANCELLED;
        for (final UUID attendeeId : attendees.keySet()) {
            if (attendeeId.equals(actorId) || isBooker(booking, attendeeId)) {
                continue;
            }
            final Recipient recipient = new Recipient(personsService.read(attendeeId),
                    organization);
            final CreateNotificationDTO notification = attendeeNotification(type, booking,
                    recipient.person(), organization);
            if (before != null) {
                notification.getParams().putAll(previousParams(before));
            }
            enqueue(notification, calendars.bookingAttachment(booking, organization, cancelled,
                    recipient.address()));
        }
    }

    /**
     * A notification to an attendee of a room booking, naming the booker as organizer.
     */
    static CreateNotificationDTO attendeeNotification(final NotificationType type,
            final DeskBookingDTO booking, final PersonDTO attendee, final String organization) {
        final CreateNotificationDTO notification = notification(type, booking, attendee,
                organization, null);
        final BookingPersonDTO booker = booking.getPerson();
        final String organizer = booker == null ? null
                : name(booker.firstName(), booker.lastName());
        notification.getParams().put(ORGANIZER, organizer == null ? "" : organizer);
        notification.getParams().putIfAbsent("title", "");
        return notification;
    }

    /**
     * Whether attendees learn about a change: another room, date, time or title.
     */
    static boolean meetingChanged(final DeskBookingDTO before, final DeskBookingDTO after) {
        return !Objects.equals(before.getDeskId(), after.getDeskId())
                || !Objects.equals(before.getDate(), after.getDate())
                || !Objects.equals(before.getStartTime(), after.getStartTime())
                || !Objects.equals(before.getEndTime(), after.getEndTime())
                || !Objects.equals(before.getTitle(), after.getTitle());
    }

    /**
     * The attendees of a booking by person ID, in their order.
     */
    static Map<UUID, BookingPersonDTO> attendees(final DeskBookingDTO booking) {
        final Map<UUID, BookingPersonDTO> attendees = new LinkedHashMap<>();
        if (booking.getAttendees() != null) {
            booking.getAttendees().forEach(attendee -> attendees.put(attendee.id(), attendee));
        }
        return attendees;
    }

    private static UUID creatorId(final DeskBookingDTO booking) {
        return booking.getCreatedBy() == null ? null : booking.getCreatedBy().id();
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
     * {@code DESK_BOOKING_CHANGED} if the booker or an unknown person changed the booking,
     * {@code DESK_BOOKING_CHANGED_BY_OTHER} if someone else did.
     */
    static NotificationType changedType(final DeskBookingDTO booking, final UUID actorId) {
        return actorId == null || isBooker(booking, actorId)
                ? NotificationType.DESK_BOOKING_CHANGED
                : NotificationType.DESK_BOOKING_CHANGED_BY_OTHER;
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

    /**
     * The recipient of a notification and the name of the organization it is about.
     */
    private record Recipient(PersonDTO person, String organization) {
        NotificationRecipientDTO address() {
            return new NotificationRecipientDTO(person.getId(), person.getEmail(),
                    name(person.getFirstName(), person.getLastName()));
        }
    }

    private Recipient recipient(final UUID personId, final UUID organizationId)
            throws DataNotFoundException {
        return new Recipient(personsService.read(personId),
                organizationsService.read(organizationId).getName());
    }

    private void enqueue(final CreateNotificationDTO notification,
            final NotificationAttachmentDTO... attachments) {
        notification.setAttachments(new ArrayList<>(List.of(attachments)));
        notificationsService.enqueue(notification);
    }

    /**
     * The series as invitation, or as cancellation once it has no occurrences left.
     */
    private NotificationAttachmentDTO seriesAttachment(final DeskBookingSeriesDTO series,
            final Recipient recipient) {
        final boolean empty = series.getOccurrences() == null
                || series.getOccurrences().isEmpty();
        return calendars.seriesAttachment(series, recipient.organization(), empty,
                recipient.address());
    }

    /**
     * Desk, floor plan, date and slot of a booking before a change.
     */
    static Map<String, String> previousParams(final DeskBookingDTO before) {
        final Map<String, String> params = new HashMap<>(Map.of(
                "previousDesk", before.getDeskNumber(),
                "previousFloorPlan", before.getFloorPlanName(),
                "previousDate", before.getDate().toString(),
                "previousSlot", before.getSlot().name()));
        if (before.getStartTime() != null && before.getEndTime() != null) {
            params.put("previousStartTime", TIME.format(before.getStartTime()));
            params.put("previousEndTime", TIME.format(before.getEndTime()));
        }
        return params;
    }

    /**
     * @param actor
     *         name of the person who made the change for the booker, if not the booker
     */
    static CreateNotificationDTO seriesNotification(final NotificationType type,
            final DeskBookingSeriesDTO series, final PersonDTO person, final String organization,
            final String actor) {
        final CreateNotificationDTO notification = new CreateNotificationDTO();
        notification.setType(type);
        notification.setRecipient(new NotificationRecipientDTO(person.getId(), person.getEmail(),
                name(person.getFirstName(), person.getLastName())));
        notification.setOrganizationId(series.getOrganizationId());
        final Map<String, String> params = new HashMap<>(Map.of(
                "organization", organization,
                "floorPlan", series.getFloorPlanName(),
                "desk", series.getDeskNumber(),
                "slot", series.getSlot().name(),
                "startDate", series.getStartDate().toString(),
                "endDate", series.getEndDate().toString(),
                "frequency", series.getFrequency().name(),
                "interval", String.valueOf(series.getInterval()),
                "weekdays", series.getWeekdays() == null ? "" : series.getWeekdays().stream()
                        .sorted()
                        .map(Enum::name)
                        .collect(Collectors.joining(",")),
                "type", type(series.getDeskType())));
        if (actor != null) {
            params.put(ACTOR, actor);
        }
        notification.setParams(params);
        return notification;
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
                "slot", booking.getSlot().name(),
                "type", type(booking.getDeskType())));
        if (booking.getStartTime() != null && booking.getEndTime() != null) {
            params.put("startTime", TIME.format(booking.getStartTime()));
            params.put("endTime", TIME.format(booking.getEndTime()));
        }
        if (booking.getTitle() != null) {
            params.put("title", booking.getTitle());
        }
        if (actor != null) {
            params.put(ACTOR, actor);
        }
        notification.setParams(params);
        return notification;
    }

    /**
     * The name of the desk type for the templates, which name the booked resource after it.
     */
    private static String type(final DeskType type) {
        return (type == null ? DeskType.DESK : type).name();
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
