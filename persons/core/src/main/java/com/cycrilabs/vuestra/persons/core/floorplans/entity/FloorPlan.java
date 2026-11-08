package com.cycrilabs.vuestra.persons.core.floorplans.entity;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Version;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;
import com.cycrilabs.vuestra.persons.core.organizations.entity.Team;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person;

/**
 * Floor plan of an organization, i.e. a juristic person. The layout is the full vx-floor-editor
 * {@code FloorPlan} JSON; bookable desks are markers of the layout. Desks and their bookings are
 * deleted with the floor plan by the database.
 */
@Getter
@Setter
@Entity
public class FloorPlan extends BaseEntity {
    public static final String COLUMN_ORGANIZATION_ID = "organization_id";
    public static final LocalTime DEFAULT_OPENS_AT = LocalTime.of(7, 0);
    public static final LocalTime DEFAULT_CLOSES_AT = LocalTime.of(20, 0);

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_ORGANIZATION_ID,
            foreignKey = @ForeignKey(name = "fk_floor_plan_organization"))
    private Person organization;
    @NotBlank
    private String name;
    @NotBlank
    private String building;
    @NotNull
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> layout = emptyLayout();
    @Version
    private long version;
    /**
     * Teams whose members may book desks of the plan; everyone if empty.
     */
    @ManyToMany
    @JoinTable(name = "floor_plan_team",
            joinColumns = @JoinColumn(name = "floor_plan_id",
                    foreignKey = @ForeignKey(name = "fk_floor_plan_team_floor_plan")),
            inverseJoinColumns = @JoinColumn(name = "team_id",
                    foreignKey = @ForeignKey(name = "fk_floor_plan_team_team")))
    private Set<Team> teams = new HashSet<>();
    /**
     * Whether employees outside the {@link #teams} don't see the plan; admins and owners always
     * see it.
     */
    private boolean hiddenFromOthers;
    /**
     * Weekdays on which desks of the plan can be booked.
     */
    @NotEmpty
    @Convert(converter = DayOfWeekSetConverter.class)
    private Set<DayOfWeek> bookableWeekdays = EnumSet.allOf(DayOfWeek.class);
    /**
     * Share of the active desks that can be booked per half day; 100 is no cap.
     */
    @Min(1)
    @Max(100)
    private int capacityPercent = 100;
    /**
     * Opening hours, in which meeting rooms of the plan can be booked.
     */
    @NotNull
    private LocalTime opensAt = DEFAULT_OPENS_AT;
    @NotNull
    private LocalTime closesAt = DEFAULT_CLOSES_AT;
    @OneToMany(mappedBy = "floorPlan")
    @OrderBy("deskNumber")
    private List<Desk> desks = new ArrayList<>();

    /**
     * Layout without floors, in the default canvas size of the editor.
     */
    public static Map<String, Object> emptyLayout() {
        final Map<String, Object> layout = new LinkedHashMap<>();
        layout.put("width", 1000);
        layout.put("height", 600);
        layout.put("floors", new ArrayList<>());
        return layout;
    }
}
