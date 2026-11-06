package com.cycrilabs.vuestra.persons.core.floorplans.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Days on which a floor plan cannot be booked, both dates inclusive. Closures are deleted with
 * their floor plan by the database.
 */
@Getter
@Setter
@Entity
public class FloorPlanClosure extends BaseEntity {
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "floor_plan_id",
            foreignKey = @ForeignKey(name = "fk_floor_plan_closure_floor_plan"))
    @OnDelete(action = OnDeleteAction.CASCADE)
    private FloorPlan floorPlan;
    @NotNull
    @Column(name = "from_date")
    private LocalDate from;
    @NotNull
    @Column(name = "until_date")
    private LocalDate until;
    @Size(max = 255)
    private String reason;

    public boolean covers(@NotNull final LocalDate date) {
        return !date.isBefore(from) && !date.isAfter(until);
    }
}
