package com.cycrilabs.vuestra.persons.core.floorplans.entity;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

@Getter
@Setter
@Entity
@Table(uniqueConstraints = {
        @UniqueConstraint(name = "uk_desk_booking_date",
                columnNames = { "desk_id", "bookingDate" })
})
@NamedQuery(name = DeskBooking.FIND_BY_DESK_AND_DATE,
        query = "SELECT db FROM DeskBooking db WHERE db.desk.id = :deskId AND db.bookingDate = :bookingDate")
@NamedQuery(name = DeskBooking.FIND_BY_FLOOR_PLAN_AND_DATE,
        query = "SELECT db FROM DeskBooking db WHERE db.desk.floorPlan.id = :floorPlanId AND db.bookingDate = :bookingDate")
@NamedQuery(name = DeskBooking.FIND_BY_FILTER,
        query = "SELECT db FROM DeskBooking db WHERE " +
                "(:userId IS NULL OR db.userId = :userId) AND " +
                "(:deskId IS NULL OR db.desk.id = :deskId) AND " +
                "(:startDate IS NULL OR db.bookingDate >= :startDate) AND " +
                "(:endDate IS NULL OR db.bookingDate <= :endDate)")
@NamedQuery(name = DeskBooking.COUNT_BY_FILTER,
        query = "SELECT COUNT(db) FROM DeskBooking db WHERE " +
                "(:userId IS NULL OR db.userId = :userId) AND " +
                "(:deskId IS NULL OR db.desk.id = :deskId) AND " +
                "(:startDate IS NULL OR db.bookingDate >= :startDate) AND " +
                "(:endDate IS NULL OR db.bookingDate <= :endDate)")
public class DeskBooking extends BaseEntity {
    public static final String FIND_BY_DESK_AND_DATE = "DeskBooking.findByDeskAndDate";
    public static final String FIND_BY_FLOOR_PLAN_AND_DATE = "DeskBooking.findByFloorPlanAndDate";
    public static final String FIND_BY_FILTER = "DeskBooking.findByFilter";
    public static final String COUNT_BY_FILTER = "DeskBooking.countByFilter";

    public static final String COLUMN_DESK_ID = "desk_id";

    @NotNull
    @ManyToOne
    @JoinColumn(name = COLUMN_DESK_ID, foreignKey = @ForeignKey(name = "fk_desk"), nullable = false)
    private Desk desk;

    @NotNull
    @Column(nullable = false)
    private UUID userId;

    @NotNull
    @Column(nullable = false)
    private LocalDate bookingDate;
}
