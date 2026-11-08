package com.cycrilabs.vuestra.persons.core.floorplans.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.InvalidFloorPlanException;
import com.cycrilabs.vuestra.persons.core.floorplans.control.FloorPlanLayouts.DeskMarker;
import com.cycrilabs.vuestra.properties.ext.control.PropertyValues;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionDTO;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyType;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

class FloorPlanLayoutsTest {
    private static final UUID TEAM = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final Set<UUID> TEAMS = Set.of(TEAM);
    private static final Map<DeskType, List<PropertyDefinitionDTO>> PROPERTIES = Map.of(
            DeskType.DESK, List.of(property("monitor", PropertyType.CHECKBOX),
                    property("size", PropertyType.NUMBER)),
            DeskType.PARKING_SPACE, List.of(property("charging", PropertyType.CHECKBOX)));

    private static Map<String, Object> layout(final Object... floors) {
        return Map.of("width", 1000, "height", 600, "floors", List.of(floors));
    }

    private static Map<String, Object> floor(final String id, final Object... markers) {
        return Map.of("id", id, "name", "Floor " + id, "walls", List.of(),
                "markers", List.of(markers));
    }

    private static Map<String, Object> marker(final String id, final Object desk) {
        final Map<String, Object> data = new HashMap<>();
        data.put("desk", desk);
        return Map.of("id", id, "x", 10, "y", 20, "data", data);
    }

    private static Map<String, Object> desk(final Object number) {
        final Map<String, Object> desk = new HashMap<>();
        desk.put("number", number);
        return desk;
    }

    private static List<String> errorCodes(final Map<String, Object> layout) {
        try {
            FloorPlanLayouts.deskMarkers(layout, PROPERTIES, TEAMS);
        } catch (final InvalidFloorPlanException e) {
            return e.getDetails().stream().map(APIErrorDetailDTO::getErrorCode).toList();
        }
        return List.of();
    }

    @Test
    void readsTheDeskMarkersOfAllFloors() {
        final Map<String, Object> desk = desk(" A-12 ");
        desk.put("description", "Window seat");
        final Map<String, Object> inactive = desk("B-1");
        inactive.put("active", false);
        final Map<String, Object> layout = layout(
                floor("floor-1", marker("m1", desk), Map.of("id", "plant", "icon", "eco")),
                floor("floor-2", marker("m2", inactive)));

        assertThat(FloorPlanLayouts.deskMarkers(layout, PROPERTIES, TEAMS)).containsExactly(
                new DeskMarker("m1", "floor-1", "A-12", DeskType.DESK, null, "Window seat", true,
                        Map.of(), Set.of()),
                new DeskMarker("m2", "floor-2", "B-1", DeskType.DESK, null, null, false,
                        Map.of(), Set.of()));
    }

    @Test
    void readsTheMarkerPositionsOfAllFloors() {
        final Map<String, Object> layout = layout(floor("f1", marker("m1", desk("A-1"))),
                floor("f2", Map.of("id", "m2", "x", 1.5, "y", 2), Map.of("id", "m3")));

        assertThat(FloorPlanLayouts.markerPositions(layout))
                .containsOnlyKeys("m1", "m2")
                .containsEntry("m1", new DeskSuggestions.Position(10, 20))
                .containsEntry("m2", new DeskSuggestions.Position(1.5, 2));
        assertThat(FloorPlanLayouts.markerPositions(null)).isEmpty();
    }

    @Test
    void acceptsFloorsWithoutMarkers() {
        assertThat(FloorPlanLayouts.deskMarkers(layout(Map.of("id", "floor-1")), PROPERTIES, TEAMS)).isEmpty();
    }

    @Test
    void rejectsALayoutWithoutFloors() {
        assertThatThrownBy(() -> FloorPlanLayouts.deskMarkers(Map.of("width", 1000), PROPERTIES, TEAMS))
                .isInstanceOf(InvalidFloorPlanException.class)
                .hasMessageContaining("no list of floors");
    }

    @Test
    void rejectsFloorsWithoutId() {
        assertThat(errorCodes(layout(Map.of("name", "Floor 1"), "floor")))
                .containsExactly(FloorPlanLayouts.LAYOUT_INVALID, FloorPlanLayouts.LAYOUT_INVALID);
    }

    @Test
    void rejectsBlankAndDuplicateDeskNumbers() {
        final Map<String, Object> layout = layout(
                floor("floor-1", marker("m1", desk("A-1")), marker("m2", desk(" "))),
                floor("floor-2", marker("m3", desk("A-1")), marker("m4", desk(null))));

        assertThat(errorCodes(layout)).containsExactly(FloorPlanLayouts.DESK_NUMBER_BLANK,
                FloorPlanLayouts.DESK_NUMBER_DUPLICATE, FloorPlanLayouts.DESK_NUMBER_BLANK);
    }

    @Test
    void rejectsDuplicateDeskMarkers() {
        final Map<String, Object> layout = layout(
                floor("floor-1", marker("m1", desk("A-1"))),
                floor("floor-2", marker("m1", desk("A-2"))));

        assertThat(errorCodes(layout)).containsExactly(FloorPlanLayouts.DESK_MARKER_DUPLICATE);
    }

    @Test
    void rejectsMalformedDesks() {
        final Map<String, Object> description = desk("A-2");
        description.put("description", 42);
        final Map<String, Object> active = desk("A-3");
        active.put("active", "yes");
        final Map<String, Object> layout = layout(floor("floor-1",
                marker("m1", "A-1"), marker("m2", description), marker("m3", active),
                marker("m4", desk(7)), marker("m5", desk("x".repeat(256)))));

        assertThat(errorCodes(layout)).containsExactly(FloorPlanLayouts.LAYOUT_INVALID,
                FloorPlanLayouts.LAYOUT_INVALID, FloorPlanLayouts.LAYOUT_INVALID,
                FloorPlanLayouts.LAYOUT_INVALID, FloorPlanLayouts.DESK_NUMBER_TOO_LONG);
    }

    @Test
    void pointsToTheInvalidValue() {
        assertThatThrownBy(() -> FloorPlanLayouts.deskMarkers(
                layout(floor("floor-1", marker("m1", desk("")))), PROPERTIES, TEAMS))
                .isInstanceOfSatisfying(InvalidFloorPlanException.class, e ->
                        assertThat(e.getDetails()).singleElement().satisfies(detail -> {
                            assertThat(detail.getSource())
                                    .isEqualTo("layout.floors[0].markers[0].data.desk.number");
                            assertThat(detail.getDetail()).contains("m1");
                        }));
    }

    @Test
    void normalizesNumbersAsJacksonReadsThem() {
        final Map<String, Object> layout = Map.of("width", new BigDecimal("1000"),
                "grid", new BigDecimal("20.0"), "snap", new BigDecimal("0.5"),
                "big", new BigDecimal("12345678901"),
                "floors", List.of(Map.of("id", "floor-1", "markers",
                        List.of(Map.of("x", new BigDecimal("10.25"), "size", 34L)))));

        final Map<String, Object> normalized = FloorPlanLayouts.normalize(layout);

        assertThat(normalized).containsEntry("width", 1000).containsEntry("grid", 20)
                .containsEntry("snap", 0.5).containsEntry("big", 12345678901L);
        assertThat(normalized.get("floors")).isEqualTo(List.of(Map.of("id", "floor-1",
                "markers", List.of(Map.of("x", 10.25, "size", 34)))));
    }

    @Test
    void summarizesTheFloors() {
        final Map<String, Object> layout = layout(floor("floor-1"), Map.of("name", "no id"),
                Map.of("id", "floor-2"));

        assertThat(FloorPlanLayouts.floors(layout)).containsExactly(
                new FloorDTO("floor-1", "Floor floor-1"), new FloorDTO("floor-2", null));
        assertThat(FloorPlanLayouts.floors(Map.of())).isEmpty();
    }

    private static PropertyDefinitionDTO property(final String key, final PropertyType type) {
        final PropertyDefinitionDTO definition = new PropertyDefinitionDTO();
        definition.setKey(key);
        definition.setName(key);
        definition.setType(type);
        return definition;
    }

    @Test
    void readsDefinedPropertiesAndDropsOthers() {
        final Map<String, Object> desk = desk("A-1");
        desk.put("properties", Map.of("monitor", true, "size", new BigDecimal("27"),
                "deleted", "x"));

        assertThat(FloorPlanLayouts.deskMarkers(layout(floor("floor-1", marker("m1", desk))),
                PROPERTIES, TEAMS)).singleElement()
                .extracting(DeskMarker::properties)
                .isEqualTo(Map.of("monitor", true, "size", 27));
    }

    @Test
    void rejectsInvalidPropertyValues() {
        final Map<String, Object> invalid = desk("A-1");
        invalid.put("properties", Map.of("monitor", "yes"));
        final Map<String, Object> malformed = desk("A-2");
        malformed.put("properties", List.of());

        assertThatThrownBy(() -> FloorPlanLayouts.deskMarkers(layout(floor("floor-1",
                marker("m1", invalid), marker("m2", malformed))), PROPERTIES, TEAMS))
                .isInstanceOfSatisfying(InvalidFloorPlanException.class, e ->
                        assertThat(e.getDetails())
                                .extracting(APIErrorDetailDTO::getErrorCode,
                                        APIErrorDetailDTO::getSource)
                                .containsExactly(
                                        tuple(PropertyValues.PROPERTY_VALUE_INVALID,
                                                "layout.floors[0].markers[0].data.desk"
                                                        + ".properties.monitor"),
                                        tuple(FloorPlanLayouts.LAYOUT_INVALID,
                                                "layout.floors[0].markers[1].data.desk"
                                                        + ".properties")));
    }

    @Test
    void replacesDeskPropertiesInACopy() {
        final Map<String, Object> kept = desk("A-1");
        kept.put("properties", Map.of("monitor", true));
        final Map<String, Object> cleaned = desk("A-2");
        cleaned.put("properties", Map.of("monitor", true, "size", 27));
        final Map<String, Object> layout = layout(floor("floor-1", marker("m1", kept),
                marker("m2", cleaned)));

        final Map<String, Object> copy = FloorPlanLayouts.replaceDeskProperties(layout,
                (type, values) -> values.containsKey("size") ? Map.of("size", 27) : values)
                .orElseThrow();

        assertThat(FloorPlanLayouts.deskMarkers(copy, PROPERTIES, TEAMS))
                .extracting(DeskMarker::properties)
                .containsExactly(Map.of("monitor", true), Map.of("size", 27));
        assertThat(FloorPlanLayouts.deskMarkers(layout, PROPERTIES, TEAMS))
                .extracting(DeskMarker::properties)
                .containsExactly(Map.of("monitor", true), Map.of("monitor", true, "size", 27));
        assertThat(FloorPlanLayouts.replaceDeskProperties(layout, (type, values) -> values))
                .isEmpty();
    }

    @Test
    void readsTeamsOfTheOrganization() {
        final Map<String, Object> desk = desk("A-1");
        desk.put("teams", List.of(TEAM.toString()));

        assertThat(FloorPlanLayouts.deskMarkers(layout(floor("floor-1", marker("m1", desk))),
                PROPERTIES, TEAMS)).singleElement()
                .extracting(DeskMarker::teams)
                .isEqualTo(Set.of(TEAM));
    }

    @Test
    void rejectsUnknownAndMalformedTeams() {
        final Map<String, Object> unknown = desk("A-1");
        unknown.put("teams", List.of(UUID.randomUUID().toString(), "x"));
        final Map<String, Object> malformed = desk("A-2");
        malformed.put("teams", TEAM.toString());

        assertThat(errorCodes(layout(floor("floor-1", marker("m1", unknown),
                marker("m2", malformed))))).containsExactly(FloorPlanLayouts.DESK_TEAM_INVALID,
                FloorPlanLayouts.DESK_TEAM_INVALID, FloorPlanLayouts.LAYOUT_INVALID);
    }

    @Test
    void readsTypesAndRoomCapacities() {
        final Map<String, Object> parking = desk("P-1");
        parking.put("type", "PARKING_SPACE");
        parking.put("capacity", 4);
        final Map<String, Object> room = desk("R-1");
        room.put("type", "MEETING_ROOM");
        room.put("capacity", new BigDecimal("8"));

        assertThat(FloorPlanLayouts.deskMarkers(layout(floor("floor-1", marker("m1", desk("A-1")),
                marker("m2", parking), marker("m3", room))), PROPERTIES, TEAMS))
                .extracting(DeskMarker::type, DeskMarker::capacity)
                .containsExactly(tuple(DeskType.DESK, null), tuple(DeskType.PARKING_SPACE, null),
                        tuple(DeskType.MEETING_ROOM, 8));
    }

    @Test
    void rejectsUnknownTypesAndInvalidRoomCapacities() {
        final Map<String, Object> unknown = desk("A-1");
        unknown.put("type", "LOCKER");
        final Map<String, Object> missing = desk("R-1");
        missing.put("type", "MEETING_ROOM");
        final Map<String, Object> fraction = desk("R-2");
        fraction.put("type", "MEETING_ROOM");
        fraction.put("capacity", 2.5);
        final Map<String, Object> tooLarge = desk("R-3");
        tooLarge.put("type", "MEETING_ROOM");
        tooLarge.put("capacity", FloorPlanLayouts.MAX_ROOM_CAPACITY + 1);

        assertThat(errorCodes(layout(floor("floor-1", marker("m1", unknown),
                marker("m2", missing), marker("m3", fraction), marker("m4", tooLarge)))))
                .containsExactly(FloorPlanLayouts.DESK_TYPE_INVALID,
                        FloorPlanLayouts.ROOM_CAPACITY_INVALID,
                        FloorPlanLayouts.ROOM_CAPACITY_INVALID,
                        FloorPlanLayouts.ROOM_CAPACITY_INVALID);
    }

    @Test
    void readsThePropertiesOfTheMarkersType() {
        final Map<String, Object> parking = desk("P-1");
        parking.put("type", "PARKING_SPACE");
        parking.put("properties", Map.of("charging", true, "monitor", true));
        final Map<String, Object> room = desk("R-1");
        room.put("type", "MEETING_ROOM");
        room.put("capacity", 6);
        room.put("properties", Map.of("monitor", true));

        assertThat(FloorPlanLayouts.deskMarkers(layout(floor("floor-1", marker("m1", parking),
                marker("m2", room))), PROPERTIES, TEAMS))
                .extracting(DeskMarker::properties)
                .containsExactly(Map.of("charging", true), Map.of());
    }

    @Test
    void replacesDeskPropertiesWithTheMarkersType() {
        final Map<String, Object> parking = desk("P-1");
        parking.put("type", "PARKING_SPACE");
        parking.put("properties", Map.of("charging", true));
        final Map<String, Object> desk = desk("A-1");
        desk.put("properties", Map.of("monitor", true));

        final Map<String, Object> copy = FloorPlanLayouts.replaceDeskProperties(
                layout(floor("floor-1", marker("m1", parking), marker("m2", desk))),
                (type, values) -> type == DeskType.PARKING_SPACE ? Map.of() : values)
                .orElseThrow();

        assertThat(FloorPlanLayouts.deskMarkers(copy, PROPERTIES, TEAMS))
                .extracting(DeskMarker::properties)
                .containsExactly(Map.of(), Map.of("monitor", true));
    }
}
