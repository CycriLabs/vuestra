package com.cycrilabs.vuestra.persons.core.floorplans.entity;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person;

/**
 * Booking of a desk by a person for a slot of a day. Bookings are deleted with their desk by the
 * database.
 */
@Getter
@Setter
@Entity
@Table(uniqueConstraints = {
        @UniqueConstraint(name = "uk_desk_booking_desk_date_slot",
                columnNames = { DeskBooking.COLUMN_DESK_ID, DeskBooking.COLUMN_BOOKING_DATE,
                        DeskBooking.COLUMN_SLOT })
})
@NamedQuery(name = DeskBooking.FIND_BY_DESK_AND_DATE,
        query = "SELECT db FROM DeskBooking db WHERE db.desk.id = :deskId "
                + "AND db.bookingDate = :bookingDate")
@NamedQuery(name = DeskBooking.FIND_BY_FLOOR_PLAN_AND_DATE,
        query = "SELECT db FROM DeskBooking db WHERE db.desk.floorPlan.id = :floorPlanId "
                + "AND db.bookingDate = :bookingDate")
@NamedQuery(name = DeskBooking.FIND_BY_FILTER,
        query = "SELECT db FROM DeskBooking db WHERE "
                + "(:personId IS NULL OR db.person.id = :personId) AND "
                + "(:deskId IS NULL OR db.desk.id = :deskId) AND "
                + "(:startDate IS NULL OR db.bookingDate >= :startDate) AND "
                + "(:endDate IS NULL OR db.bookingDate <= :endDate) "
                + "ORDER BY db.bookingDate")
@NamedQuery(name = DeskBooking.COUNT_BY_FILTER,
        query = "SELECT COUNT(db) FROM DeskBooking db WHERE "
                + "(:personId IS NULL OR db.person.id = :personId) AND "
                + "(:deskId IS NULL OR db.desk.id = :deskId) AND "
                + "(:startDate IS NULL OR db.bookingDate >= :startDate) AND "
                + "(:endDate IS NULL OR db.bookingDate <= :endDate)")
public class DeskBooking extends BaseEntity {
    public static final String FIND_BY_DESK_AND_DATE = "DeskBooking.findByDeskAndDate";
    public static final String FIND_BY_FLOOR_PLAN_AND_DATE = "DeskBooking.findByFloorPlanAndDate";
    public static final String FIND_BY_FILTER = "DeskBooking.findByFilter";
    public static final String COUNT_BY_FILTER = "DeskBooking.countByFilter";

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
    @NotNull
    private LocalDate bookingDate;
    @NotNull
    @Enumerated(EnumType.STRING)
    private DeskBookingSlot slot;
}
