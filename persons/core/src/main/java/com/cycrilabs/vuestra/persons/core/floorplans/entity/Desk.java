package com.cycrilabs.vuestra.persons.core.floorplans.entity;

import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

@Getter
@Setter
@Entity
@Table(uniqueConstraints = {
        @UniqueConstraint(name = "cuk_desk_number_floor_plan",
                columnNames = { Desk.COLUMN_DESK_NUMBER, Desk.COLUMN_FLOOR_PLAN_ID })
})
public class Desk extends BaseEntity {
    public static final String COLUMN_DESK_NUMBER = "deskNumber";
    public static final String COLUMN_FLOOR_PLAN_ID = "floor_plan_id";

    @NotBlank
    @Column(nullable = false)
    private String deskNumber;

    @NotNull
    @Column(nullable = false)
    private Integer positionX;

    @NotNull
    @Column(nullable = false)
    private Integer positionY;

    @Column
    private String description;

    @NotNull
    @ManyToOne
    @JoinColumn(name = COLUMN_FLOOR_PLAN_ID,
            foreignKey = @ForeignKey(name = "fk_floorPlan"),
            nullable = false)
    private FloorPlan floorPlan;

    @OneToMany(mappedBy = "desk",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY)
    private List<DeskBooking> bookings;
}
