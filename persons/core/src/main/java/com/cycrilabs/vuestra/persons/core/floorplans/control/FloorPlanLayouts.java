package com.cycrilabs.vuestra.persons.core.floorplans.control;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiFunction;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.InvalidFloorPlanException;
import com.cycrilabs.vuestra.properties.ext.control.PropertyValues;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionDTO;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

/**
 * Reads floors and desk markers of a floor plan layout, i.e. the vx-floor-editor
 * {@code FloorPlan} JSON. Bookable desks are the markers with a {@code data.desk} payload:
 * {@code { "desk": { "number": "A-12", "type": "DESK", "description": "Window seat",
 * "active": true, "properties": { "monitor": true }, "teams": [ "<team ID>" ] } }}. The type is a
 * {@link DeskType}, {@code DESK} if missing; meeting rooms also have a {@code capacity} (seats).
 * The properties are the values of the properties of the type by key; the teams restrict who may
 * book the desk.
 */
public final class FloorPlanLayouts {
    public static final String LAYOUT_INVALID = "FLOOR_PLAN_LAYOUT_INVALID";
    public static final String DESK_NUMBER_BLANK = "DESK_NUMBER_BLANK";
    public static final String DESK_NUMBER_TOO_LONG = "DESK_NUMBER_TOO_LONG";
    public static final String DESK_NUMBER_DUPLICATE = "DESK_NUMBER_DUPLICATE";
    public static final String DESK_DESCRIPTION_TOO_LONG = "DESK_DESCRIPTION_TOO_LONG";
    public static final String DESK_MARKER_DUPLICATE = "DESK_MARKER_DUPLICATE";
    public static final String DESK_TEAM_INVALID = "DESK_TEAM_INVALID";
    public static final String DESK_TYPE_INVALID = "DESK_TYPE_INVALID";
    public static final String ROOM_CAPACITY_INVALID = "ROOM_CAPACITY_INVALID";
    /**
     * Maximum seats of a meeting room.
     */
    public static final int MAX_ROOM_CAPACITY = 999;

    /**
     * Maximum length of IDs, desk numbers and descriptions, as stored in the database.
     */
    static final int MAX_LENGTH = 255;

    private FloorPlanLayouts() {
    }

    /**
     * A marker of the layout that is a bookable desk.
     */
    public record DeskMarker(String markerId, String floorId, String number, DeskType type,
                             Integer capacity, String description, boolean active,
                             Map<String, Object> properties, Set<UUID> teams) {
    }

    /**
     * The layout with the number types JSON is read with by Hibernate (Jackson): integers as
     * {@link Integer}, {@link Long} or {@link BigInteger}, decimals as {@link Double}. Layouts
     * read by JSON-B contain {@link BigDecimal}s instead, which never equal the snapshot Hibernate
     * keeps of the layout, so the floor plan would be written, and its version incremented, on
     * every flush.
     */
    @NotNull
    public static Map<String, Object> normalize(@NotNull final Map<String, Object> layout) {
        final Map<String, Object> normalized = new LinkedHashMap<>();
        layout.forEach((key, value) -> normalized.put(key, normalizeValue(value)));
        return normalized;
    }

    private static Object normalizeValue(final Object value) {
        if (value instanceof final Map<?, ?> map) {
            final Map<String, Object> normalized = new LinkedHashMap<>();
            map.forEach((key, item) -> normalized.put(String.valueOf(key), normalizeValue(item)));
            return normalized;
        }
        if (value instanceof final List<?> list) {
            return list.stream().map(FloorPlanLayouts::normalizeValue)
                    .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
        }
        if (value instanceof final Number number && !(value instanceof Integer)) {
            return normalizeNumber(new BigDecimal(number.toString()));
        }
        return value;
    }

    private static Number normalizeNumber(final BigDecimal number) {
        if (number.signum() != 0 && number.stripTrailingZeros().scale() > 0) {
            return number.doubleValue();
        }
        final BigInteger integer = number.toBigInteger();
        if (integer.bitLength() < Integer.SIZE) {
            return integer.intValue();
        }
        if (integer.bitLength() < Long.SIZE) {
            return integer.longValue();
        }
        return integer;
    }

    /**
     * The positions of the markers of all floors by marker ID; markers without numeric
     * coordinates are skipped.
     */
    @NotNull
    public static Map<String, DeskSuggestions.Position> markerPositions(
            final Map<String, Object> layout) {
        final Map<String, DeskSuggestions.Position> positions = new HashMap<>();
        if (layout == null || !(layout.get("floors") instanceof final List<?> floors)) {
            return positions;
        }
        for (final Object floor : floors) {
            if (floor instanceof final Map<?, ?> floorMap
                    && floorMap.get("markers") instanceof final List<?> markers) {
                for (final Object marker : markers) {
                    if (marker instanceof final Map<?, ?> markerMap
                            && markerMap.get("id") instanceof final String id
                            && markerMap.get("x") instanceof final Number x
                            && markerMap.get("y") instanceof final Number y) {
                        positions.put(id, new DeskSuggestions.Position(x.doubleValue(),
                                y.doubleValue()));
                    }
                }
            }
        }
        return positions;
    }

    /**
     * The floors of the layout; malformed floors are skipped.
     */
    @NotNull
    public static List<FloorDTO> floors(final Map<String, Object> layout) {
        if (layout == null || !(layout.get("floors") instanceof final List<?> floors)) {
            return List.of();
        }
        return floors.stream()
                .filter(Map.class::isInstance)
                .map(Map.class::cast)
                .filter(floor -> floor.get("id") instanceof String)
                .map(floor -> new FloorDTO((String) floor.get("id"),
                        floor.get("name") instanceof final String name ? name : null))
                .toList();
    }

    /**
     * The desk markers of the layout, in the order of the layout, with the values of the
     * properties defined for their type; values of other keys are dropped and {@code required} is
     * not checked, so that adding a required property never blocks saving an existing layout.
     *
     * @param properties
     *         the property definitions per type; types without are treated as having none
     * @throws InvalidFloorPlanException
     *         with all violations, if the layout has no floors, floors or desk markers are
     *         malformed, desk numbers or markers are not unique, types or room capacities are
     *         invalid, property values are invalid, or teams are none of the given ones
     */
    @NotNull
    public static List<DeskMarker> deskMarkers(@NotNull final Map<String, Object> layout,
            @NotNull final Map<DeskType, List<PropertyDefinitionDTO>> properties,
            @NotNull final Set<UUID> teamIds) {
        final List<APIErrorDetailDTO> errors = new ArrayList<>();
        final List<DeskMarker> desks = new ArrayList<>();
        if (!(layout.get("floors") instanceof final List<?> floors)) {
            throw new InvalidFloorPlanException(LAYOUT_INVALID,
                    "The layout has no list of floors.");
        }

        final Set<String> floorIds = new HashSet<>();
        final Set<String> markerIds = new HashSet<>();
        final Set<String> numbers = new HashSet<>();
        for (int i = 0; i < floors.size(); i++) {
            final String floorPath = "layout.floors[" + i + "]";
            if (!(floors.get(i) instanceof final Map<?, ?> floor)) {
                errors.add(error(LAYOUT_INVALID, floorPath, "The floor is not an object.", null));
                continue;
            }
            final String floorId = id(floor.get("id"));
            if (floorId == null) {
                errors.add(error(LAYOUT_INVALID, floorPath + ".id",
                        "The floor has no valid ID.", floor.get("id")));
                continue;
            }
            if (!floorIds.add(floorId)) {
                errors.add(error(LAYOUT_INVALID, floorPath + ".id",
                        MessageFormat.format("The floor ID \"{0}\" is not unique.", floorId),
                        floorId));
            }

            final Object markers = floor.get("markers");
            if (markers == null) {
                continue;
            }
            if (!(markers instanceof final List<?> markerList)) {
                errors.add(error(LAYOUT_INVALID, floorPath + ".markers",
                        "The markers are not a list.", null));
                continue;
            }
            for (int j = 0; j < markerList.size(); j++) {
                final String markerPath = floorPath + ".markers[" + j + "]";
                if (markerList.get(j) instanceof final Map<?, ?> marker
                        && marker.get("data") instanceof final Map<?, ?> data
                        && data.containsKey("desk")) {
                    readDesk(marker, data.get("desk"), floorId, markerPath, markerIds, numbers,
                            properties, teamIds, errors).ifPresent(desks::add);
                }
            }
        }

        if (!errors.isEmpty()) {
            throw new InvalidFloorPlanException(errors);
        }
        return desks;
    }

    private static Optional<DeskMarker> readDesk(final Map<?, ?> marker,
            final Object deskData, final String floorId, final String markerPath,
            final Set<String> markerIds, final Set<String> numbers,
            final Map<DeskType, List<PropertyDefinitionDTO>> definitions,
            final Set<UUID> teamIds, final List<APIErrorDetailDTO> errors) {
        final String deskPath = markerPath + ".data.desk";
        final String markerId = id(marker.get("id"));
        if (markerId == null) {
            errors.add(error(LAYOUT_INVALID, markerPath + ".id", "The desk marker has no valid ID.",
                    marker.get("id")));
            return Optional.empty();
        }
        if (!(deskData instanceof final Map<?, ?> desk)) {
            errors.add(error(LAYOUT_INVALID, deskPath, MessageFormat.format(
                    "The desk of marker \"{0}\" is not an object.", markerId), null));
            return Optional.empty();
        }

        final int errorCount = errors.size();
        if (!markerIds.add(markerId)) {
            errors.add(error(DESK_MARKER_DUPLICATE, markerPath + ".id", MessageFormat.format(
                    "The marker ID \"{0}\" is used by several desks.", markerId), markerId));
        }

        final Object rawNumber = desk.get("number");
        final String number = rawNumber instanceof final String text ? text.trim() : null;
        if (rawNumber != null && !(rawNumber instanceof String)) {
            errors.add(error(LAYOUT_INVALID, deskPath + ".number", MessageFormat.format(
                    "The desk number of marker \"{0}\" is not a text.", markerId), rawNumber));
        } else if (number == null || number.isEmpty()) {
            errors.add(error(DESK_NUMBER_BLANK, deskPath + ".number", MessageFormat.format(
                    "The desk of marker \"{0}\" has no number.", markerId), rawNumber));
        } else if (number.length() > MAX_LENGTH) {
            errors.add(error(DESK_NUMBER_TOO_LONG, deskPath + ".number", MessageFormat.format(
                    "The desk number of marker \"{0}\" is longer than {1} characters.", markerId,
                    MAX_LENGTH), number));
        } else if (!numbers.add(number)) {
            errors.add(error(DESK_NUMBER_DUPLICATE, deskPath + ".number", MessageFormat.format(
                    "The desk number \"{0}\" is not unique.", number), number));
        }

        final DeskType type = readType(desk.get("type"), markerId, deskPath + ".type", errors);
        final Integer capacity = type == DeskType.MEETING_ROOM
                ? readCapacity(desk.get("capacity"), markerId, deskPath + ".capacity", errors)
                : null;

        final Object rawDescription = desk.get("description");
        String description = null;
        if (rawDescription instanceof final String text) {
            description = text.isBlank() ? null : text.trim();
            if (description != null && description.length() > MAX_LENGTH) {
                errors.add(error(DESK_DESCRIPTION_TOO_LONG, deskPath + ".description",
                        MessageFormat.format("The desk description of marker \"{0}\" is longer "
                                + "than {1} characters.", markerId, MAX_LENGTH), null));
            }
        } else if (rawDescription != null) {
            errors.add(error(LAYOUT_INVALID, deskPath + ".description", MessageFormat.format(
                    "The desk description of marker \"{0}\" is not a text.", markerId),
                    rawDescription));
        }

        final Object rawActive = desk.get("active");
        if (rawActive != null && !(rawActive instanceof Boolean)) {
            errors.add(error(LAYOUT_INVALID, deskPath + ".active", MessageFormat.format(
                    "The active flag of the desk of marker \"{0}\" is not a boolean.", markerId),
                    rawActive));
        }

        final Object rawProperties = desk.get("properties");
        Map<String, Object> values = Map.of();
        if (rawProperties instanceof final Map<?, ?> map) {
            final Map<String, Object> raw = new LinkedHashMap<>();
            map.forEach((key, value) -> raw.put(String.valueOf(key), value));
            final List<PropertyDefinitionDTO> properties = definitions.getOrDefault(
                    type == null ? DeskType.DESK : type, List.of());
            errors.addAll(PropertyValues.validate(properties, raw, deskPath + ".properties",
                    false));
            values = PropertyValues.normalize(properties, raw);
        } else if (rawProperties != null) {
            errors.add(error(LAYOUT_INVALID, deskPath + ".properties", MessageFormat.format(
                    "The properties of the desk of marker \"{0}\" are not an object.", markerId),
                    null));
        }

        final Set<UUID> teams = readTeams(desk.get("teams"), markerId, deskPath + ".teams",
                teamIds, errors);

        if (errors.size() > errorCount) {
            return Optional.empty();
        }
        return Optional.of(new DeskMarker(markerId, floorId, number, type, capacity, description,
                !Boolean.FALSE.equals(rawActive), values, teams));
    }

    /**
     * The type of the desk, {@code DESK} if missing; {@code null} if invalid.
     */
    private static DeskType readType(final Object rawType, final String markerId,
            final String source, final List<APIErrorDetailDTO> errors) {
        if (rawType == null) {
            return DeskType.DESK;
        }
        if (rawType instanceof final String text) {
            for (final DeskType type : DeskType.values()) {
                if (type.name().equals(text)) {
                    return type;
                }
            }
        }
        errors.add(error(DESK_TYPE_INVALID, source, MessageFormat.format(
                "The desk of marker \"{0}\" has no valid type.", markerId), rawType));
        return null;
    }

    /**
     * The seats of a meeting room, 1 to {@value #MAX_ROOM_CAPACITY}; {@code null} if invalid.
     */
    private static Integer readCapacity(final Object rawCapacity, final String markerId,
            final String source, final List<APIErrorDetailDTO> errors) {
        if (rawCapacity instanceof final Number number
                && new BigDecimal(number.toString()).stripTrailingZeros().scale() <= 0
                && number.doubleValue() >= 1 && number.doubleValue() <= MAX_ROOM_CAPACITY) {
            return Integer.valueOf(number.intValue());
        }
        errors.add(error(ROOM_CAPACITY_INVALID, source, MessageFormat.format(
                "The meeting room of marker \"{0}\" needs a capacity of 1 to {1} seats.",
                markerId, MAX_ROOM_CAPACITY), rawCapacity));
        return null;
    }

    private static Set<UUID> readTeams(final Object rawTeams, final String markerId,
            final String source, final Set<UUID> teamIds, final List<APIErrorDetailDTO> errors) {
        if (rawTeams == null) {
            return Set.of();
        }
        if (!(rawTeams instanceof final List<?> list)) {
            errors.add(error(LAYOUT_INVALID, source, MessageFormat.format(
                    "The teams of the desk of marker \"{0}\" are not a list.", markerId), null));
            return Set.of();
        }
        final Set<UUID> teams = new LinkedHashSet<>();
        for (int i = 0; i < list.size(); i++) {
            final UUID teamId = uuid(list.get(i));
            if (teamId == null || !teamIds.contains(teamId)) {
                errors.add(error(DESK_TEAM_INVALID, source + "[" + i + "]", MessageFormat.format(
                        "The desk of marker \"{0}\" refers to no team of the organization.",
                        markerId), list.get(i)));
            } else {
                teams.add(teamId);
            }
        }
        return teams;
    }

    private static UUID uuid(final Object value) {
        if (value instanceof final String text) {
            try {
                return UUID.fromString(text);
            } catch (final IllegalArgumentException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * A copy of the layout in which the property values of each desk marker are replaced by
     * {@code clean(type, values)}; markers whose values don't change are kept as they are.
     * Markers with an invalid type are treated as desks.
     *
     * @return the copy, or empty if no values changed
     */
    @NotNull
    public static Optional<Map<String, Object>> replaceDeskProperties(
            @NotNull final Map<String, Object> layout,
            @NotNull final BiFunction<DeskType, Map<String, Object>, Map<String, Object>> clean) {
        final Map<String, Object> copy = normalize(layout);
        boolean changed = false;
        if (copy.get("floors") instanceof final List<?> floors) {
            for (final Object floor : floors) {
                if (!(floor instanceof final Map<?, ?> floorMap)
                        || !(floorMap.get("markers") instanceof final List<?> markers)) {
                    continue;
                }
                for (final Object marker : markers) {
                    if (marker instanceof final Map<?, ?> markerMap
                            && markerMap.get("data") instanceof final Map<?, ?> data
                            && data.get("desk") instanceof final Map<?, ?> desk
                            && desk.get("properties") instanceof final Map<?, ?> values) {
                        final Map<String, Object> current = new LinkedHashMap<>();
                        values.forEach((key, value) -> current.put(String.valueOf(key), value));
                        final Map<String, Object> cleaned = clean.apply(typeOf(desk), current);
                        if (!cleaned.equals(current)) {
                            @SuppressWarnings("unchecked")
                            final Map<String, Object> deskMap = (Map<String, Object>) desk;
                            deskMap.put("properties", cleaned);
                            changed = true;
                        }
                    }
                }
            }
        }
        return changed ? Optional.of(copy) : Optional.empty();
    }

    private static DeskType typeOf(final Map<?, ?> desk) {
        if (desk.get("type") instanceof final String text) {
            for (final DeskType type : DeskType.values()) {
                if (type.name().equals(text)) {
                    return type;
                }
            }
        }
        return DeskType.DESK;
    }

    /**
     * The value as ID, if it is a non-blank text that fits into the database.
     */
    private static String id(final Object value) {
        if (value instanceof final String text && !text.isBlank() && text.length() <= MAX_LENGTH) {
            return text;
        }
        return null;
    }

    private static APIErrorDetailDTO error(final String errorCode, final String source,
            final String detail, final Object value) {
        return APIErrorDetailDTO.builder()
                .errorCode(errorCode)
                .source(source)
                .detail(detail)
                .value(value)
                .build();
    }
}
