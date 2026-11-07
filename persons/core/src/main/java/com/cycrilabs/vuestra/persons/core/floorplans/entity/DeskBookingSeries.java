package com.cycrilabs.vuestra.persons.core.floorplans.entity;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingFrequency;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingRecurrence;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person;

/**
 * Recurring booking of a desk for the same slot. Its occurrences are {@link DeskBooking}s that
 * reference the series; series are deleted with their desk by the database.
 */
@Getter
@Setter
@Entity
@Table(name = "desk_booking_series")
public class DeskBookingSeries extends BaseEntity {
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "desk_id", foreignKey = @ForeignKey(name = "fk_desk_booking_series_desk"))
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Desk desk;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "person_id",
            foreignKey = @ForeignKey(name = "fk_desk_booking_series_person"))
    private Person person;
    /**
     * The person who created the series: the booker, or an admin booking on their behalf.
     */
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id",
            foreignKey = @ForeignKey(name = "fk_desk_booking_series_created_by"))
    private Person createdBy;
    @NotNull
    @Enumerated(EnumType.STRING)
    private DeskBookingSlot slot;
    @NotNull
    private LocalDate startDate;
    @NotNull
    private LocalDate endDate;
    @NotNull
    @Enumerated(EnumType.STRING)
    private DeskBookingFrequency frequency;
    @Column(name = "interval_count")
    private int interval;
    @Convert(converter = DayOfWeekSetConverter.class)
    private Set<DayOfWeek> weekdays = EnumSet.noneOf(DayOfWeek.class);
    /**
     * Revision of the series, incremented whenever its occurrences change.
     */
    private int sequence;

    public DeskBookingRecurrence recurrence() {
        return new DeskBookingRecurrence(startDate, endDate, frequency, interval, weekdays);
    }

    public void incrementSequence() {
        sequence++;
    }
}
