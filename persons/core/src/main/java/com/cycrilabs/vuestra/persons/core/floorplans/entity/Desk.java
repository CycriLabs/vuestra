package com.cycrilabs.vuestra.persons.core.floorplans.entity;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.type.SqlTypes;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.core.organizations.entity.Team;

/**
 * Bookable desk of a floor plan, linked to a marker of the layout: a desk, a parking space or a
 * meeting room. Numbers and markers are unique within the floor plan, across all types; inactive
 * desks, e.g. during maintenance, cannot be booked.
 */
@Getter
@Setter
@Entity
@Table(uniqueConstraints = {
        @UniqueConstraint(name = "uk_desk_floor_plan_number",
                columnNames = { Desk.COLUMN_FLOOR_PLAN_ID, Desk.COLUMN_DESK_NUMBER }),
        @UniqueConstraint(name = "uk_desk_floor_plan_marker",
                columnNames = { Desk.COLUMN_FLOOR_PLAN_ID, Desk.COLUMN_MARKER_ID })
})
public class Desk extends BaseEntity {
    public static final String COLUMN_FLOOR_PLAN_ID = "floor_plan_id";
    public static final String COLUMN_DESK_NUMBER = "desk_number";
    public static final String COLUMN_MARKER_ID = "marker_id";

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_FLOOR_PLAN_ID,
            foreignKey = @ForeignKey(name = "fk_desk_floor_plan"))
    @OnDelete(action = OnDeleteAction.CASCADE)
    private FloorPlan floorPlan;
    @NotBlank
    private String markerId;
    @NotBlank
    private String floorId;
    @NotBlank
    private String deskNumber;
    private String description;
    private boolean active = true;
    @NotNull
    @Enumerated(EnumType.STRING)
    private DeskType type = DeskType.DESK;
    /**
     * Seats of a meeting room; {@code null} for other types.
     */
    private Integer capacity;
    /**
     * Values of the desk properties of the organization by key, see
     * {@link PropertyDefinition}.
     */
    @NotNull
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> properties = new LinkedHashMap<>();
    /**
     * Teams whose members may book the desk, in addition to the teams of the floor plan;
     * everyone allowed on the plan if empty.
     */
    @ManyToMany
    @JoinTable(name = "desk_team",
            joinColumns = @JoinColumn(name = "desk_id",
                    foreignKey = @ForeignKey(name = "fk_desk_team_desk")),
            inverseJoinColumns = @JoinColumn(name = "team_id",
                    foreignKey = @ForeignKey(name = "fk_desk_team_team")))
    private Set<Team> teams = new HashSet<>();
}
