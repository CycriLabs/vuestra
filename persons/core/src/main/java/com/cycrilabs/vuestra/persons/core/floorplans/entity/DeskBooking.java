package com.cycrilabs.vuestra.persons.core.floorplans.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQuery;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person;

/**
 * Booking of a desk by a person for a slot of a day; meeting rooms are booked for a time range,
 * from which the slot is derived, with a title and attendees. A desk can be booked once per date
 * and slot (unique index {@code uk_desk_booking_desk_date_slot} on bookings without a time range).
 * Bookings are deleted with their desk by the database.
 */
@Getter
@Setter
@Entity
@NamedQuery(name = DeskBooking.FIND_BY_DESK_AND_DATE,
        query = "SELECT db FROM DeskBooking db WHERE db.desk.id = :deskId "
                + "AND db.bookingDate = :bookingDate")
@NamedQuery(name = DeskBooking.FIND_BY_PERSON_AND_DATE,
        query = "SELECT db FROM DeskBooking db WHERE db.person.id = :personId "
                + "AND db.bookingDate = :bookingDate AND db.desk.type = :type")
@NamedQuery(name = DeskBooking.FIND_BY_FLOOR_PLAN_AND_DATE,
        query = "SELECT db FROM DeskBooking db JOIN FETCH db.person "
                + "WHERE db.desk.floorPlan.id = :floorPlanId AND db.bookingDate = :bookingDate")
public class DeskBooking extends BaseEntity {
    public static final String FIND_BY_DESK_AND_DATE = "DeskBooking.findByDeskAndDate";
    public static final String FIND_BY_FLOOR_PLAN_AND_DATE = "DeskBooking.findByFloorPlanAndDate";
    public static final String FIND_BY_PERSON_AND_DATE = "DeskBooking.findByPersonAndDate";

    public static final String COLUMN_DESK_ID = "desk_id";
    public static final String COLUMN_PERSON_ID = "person_id";
    public static final String COLUMN_BOOKING_DATE = "booking_date";
    public static final String COLUMN_SLOT = "slot";

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_DESK_ID, foreignKey = @ForeignKey(name = "fk_desk_booking_desk"))
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Desk desk;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_PERSON_ID,
            foreignKey = @ForeignKey(name = "fk_desk_booking_person"))
    private Person person;
    /**
     * The person who made the booking: the booker, or an admin booking on their behalf.
     */
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id",
            foreignKey = @ForeignKey(name = "fk_desk_booking_created_by"))
    private Person createdBy;
    @NotNull
    private LocalDate bookingDate;
    @NotNull
    @Enumerated(EnumType.STRING)
    private DeskBookingSlot slot;
    /**
     * Time range of a meeting room booking; {@code null} for other types.
     */
    private LocalTime startTime;
    private LocalTime endTime;
    /**
     * Title of a meeting room booking.
     */
    @Size(max = 200)
    private String title;
    /**
     * Employees invited to a meeting room booking, besides the person it is booked for.
     */
    @ManyToMany
    @JoinTable(name = "desk_booking_attendee",
            joinColumns = @JoinColumn(name = "booking_id",
                    foreignKey = @ForeignKey(name = "fk_desk_booking_attendee_booking")),
            inverseJoinColumns = @JoinColumn(name = "person_id",
                    foreignKey = @ForeignKey(name = "fk_desk_booking_attendee_person")))
    private Set<Person> attendees = new HashSet<>();
    /**
     * The series the booking is an occurrence of, if any.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "series_id", foreignKey = @ForeignKey(name = "fk_desk_booking_series"))
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private DeskBookingSeries series;
    /**
     * Revision of the booking, incremented whenever it is changed.
     */
    private int sequence;
    /**
     * When the reminder of the booking was claimed, if it was.
     */
    private LocalDateTime remindedAt;

    public void incrementSequence() {
        sequence++;
    }
}
