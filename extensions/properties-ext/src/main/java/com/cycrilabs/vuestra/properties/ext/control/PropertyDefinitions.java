package com.cycrilabs.vuestra.properties.ext.control;

import static com.cycrilabs.vuestra.properties.ext.control.PropertyValues.error;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import jakarta.validation.constraints.NotNull;

import com.github.slugify.Slugify;

import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionDTO;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionEntity;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyLimits;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyType;
import com.cycrilabs.vuestra.properties.ext.entity.SavePropertyDefinitionDTO;
import com.cycrilabs.vuestra.properties.ext.entity.SelectOptionDTO;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

/**
 * Rules for property definitions of one owner, e.g. the desk properties of an organization:
 * <ul>
 *     <li>The key is the slug of the name at creation and never changes. Names are unique per
 *     owner (ignoring case), and so are keys.</li>
 *     <li>The type cannot be changed.</li>
 *     <li>Select types need options with unique labels. Option values are kept; new options get
 *     the slug of their label.</li>
 *     <li>{@code min} must not be greater than {@code max}, {@code step} must be positive, and
 *     the default value must be a valid value.</li>
 * </ul>
 * Settings that don't apply to the type are dropped.
 */
public final class PropertyDefinitions {
    public static final String PROPERTY_NAME_BLANK = "PROPERTY_NAME_BLANK";
    public static final String PROPERTY_NAME_DUPLICATE = "PROPERTY_NAME_DUPLICATE";
    public static final String PROPERTY_TYPE_CHANGED = "PROPERTY_TYPE_CHANGED";
    public static final String PROPERTY_TYPE_NOT_SUPPORTED = "PROPERTY_TYPE_NOT_SUPPORTED";
    public static final String PROPERTY_OPTIONS_INVALID = "PROPERTY_OPTIONS_INVALID";
    public static final String PROPERTY_RANGE_INVALID = "PROPERTY_RANGE_INVALID";
    public static final String PROPERTY_DEFAULT_INVALID = "PROPERTY_DEFAULT_INVALID";
    public static final String PROPERTY_ORDER_INVALID = "PROPERTY_ORDER_INVALID";

    static final String DEFAULT_VALUE = "defaultValue";
    static final String MIN = "min";
    static final String MAX = "max";
    static final String STEP = "step";
    static final String UNIT = "unit";
    static final String MAX_LENGTH = "maxLength";
    static final String ROWS = "rows";
    static final String OPTIONS = "options";
    static final String OPTION_VALUE = "value";
    static final String OPTION_LABEL = "label";

    /**
     * Transliterates other scripts and umlauts, e.g. "Größe" to "grosse".
     */
    private static final Slugify SLUGIFY = Slugify.builder().transliterator(true).build();

    private PropertyDefinitions() {
    }

    /**
     * The key of a new definition: the slug of its name, or {@code property} if the name has no
     * letters or digits.
     */
    @NotNull
    public static String keyOf(@NotNull final String name) {
        return slug(name, "property");
    }

    /**
     * Checks a definition to create or update.
     *
     * @param supportedTypes
     *         types the owner allows
     * @param current
     *         the definition to update, {@code null} when creating one
     * @param others
     *         the other definitions of the owner
     * @return the violations, empty if the definition is valid
     */
    @NotNull
    public static List<APIErrorDetailDTO> validate(@NotNull final SavePropertyDefinitionDTO dto,
            @NotNull final Set<PropertyType> supportedTypes,
            final PropertyDefinitionEntity current,
            @NotNull final Collection<? extends PropertyDefinitionEntity> others) {
        final List<APIErrorDetailDTO> errors = new ArrayList<>();
        final String name = dto.getName() == null ? "" : dto.getName().trim();
        if (name.isEmpty()) {
            errors.add(error(PROPERTY_NAME_BLANK, "name", "The property has no name.", null));
        } else if (others.stream().anyMatch(other -> other.getName().equalsIgnoreCase(name)
                || current == null && other.getKey().equals(keyOf(name)))) {
            errors.add(error(PROPERTY_NAME_DUPLICATE, "name", MessageFormat.format(
                    "A property named \"{0}\" already exists.", name), name));
        }

        final PropertyType type = dto.getType();
        if (type == null) {
            return errors;
        }
        if (current != null && current.getType() != type) {
            errors.add(error(PROPERTY_TYPE_CHANGED, "type", MessageFormat.format(
                    "The type of \"{0}\" cannot be changed from {1} to {2}.", current.getName(),
                    current.getType(), type), type));
        } else if (!supportedTypes.contains(type)) {
            errors.add(error(PROPERTY_TYPE_NOT_SUPPORTED, "type", MessageFormat.format(
                    "Properties of type {0} are not supported here.", type), type));
        }

        if (type.isNumeric()) {
            if (dto.getMin() != null && dto.getMax() != null
                    && dto.getMin().compareTo(dto.getMax()) > 0) {
                errors.add(error(PROPERTY_RANGE_INVALID, "min",
                        "The minimum is greater than the maximum.", dto.getMin()));
            }
            if (dto.getStep() != null && dto.getStep().signum() <= 0) {
                errors.add(error(PROPERTY_RANGE_INVALID, "step", "The step is not positive.",
                        dto.getStep()));
            }
        }
        if (type.hasOptions()) {
            errors.addAll(validateOptions(dto.getOptions()));
        }

        if (errors.isEmpty() && !PropertyValues.isEmpty(dto.getDefaultValue())) {
            final PropertyDefinitionDTO definition = toDTO(preview(dto, current));
            PropertyValues.validateValue(definition,
                            PropertyValues.normalizeValue(dto.getDefaultValue()), DEFAULT_VALUE)
                    .ifPresent(violation -> errors.add(error(PROPERTY_DEFAULT_INVALID,
                            DEFAULT_VALUE, violation.getDetail(), violation.getValue())));
        }
        return errors;
    }

    /**
     * Writes a valid definition into the entity: the key when it has none yet, and everything
     * but the position.
     */
    public static void apply(@NotNull final SavePropertyDefinitionDTO dto,
            @NotNull final PropertyDefinitionEntity entity) {
        final String name = dto.getName().trim();
        if (entity.getKey() == null) {
            entity.setKey(keyOf(name));
        }
        entity.setName(name);
        entity.setDescription(blankToNull(dto.getDescription()));
        entity.setType(dto.getType());
        entity.setRequired(dto.isRequired());
        entity.setPlaceholder(blankToNull(dto.getPlaceholder()));
        entity.setSettings(settings(dto));
    }

    /**
     * The definition of the entity.
     */
    @NotNull
    public static PropertyDefinitionDTO toDTO(@NotNull final PropertyDefinitionEntity entity) {
        final PropertyDefinitionDTO dto = new PropertyDefinitionDTO();
        dto.setKey(entity.getKey());
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        dto.setType(entity.getType());
        dto.setRequired(entity.isRequired());
        dto.setPlaceholder(entity.getPlaceholder());
        dto.setPosition(entity.getPosition());
        final Map<String, Object> settings = entity.getSettings() == null ? Map.of()
                : entity.getSettings();
        dto.setDefaultValue(settings.get(DEFAULT_VALUE));
        dto.setMin(PropertyValues.toBigDecimal(settings.get(MIN)));
        dto.setMax(PropertyValues.toBigDecimal(settings.get(MAX)));
        dto.setStep(PropertyValues.toBigDecimal(settings.get(STEP)));
        dto.setUnit(settings.get(UNIT) instanceof final String unit ? unit : null);
        dto.setMaxLength(settings.get(MAX_LENGTH) instanceof final Number number
                ? number.intValue() : null);
        dto.setRows(settings.get(ROWS) instanceof final Number number ? number.intValue() : null);
        if (settings.get(OPTIONS) instanceof final List<?> options) {
            dto.setOptions(options.stream()
                    .filter(Map.class::isInstance)
                    .map(Map.class::cast)
                    .map(option -> new SelectOptionDTO(String.valueOf(option.get(OPTION_VALUE)),
                            String.valueOf(option.get(OPTION_LABEL))))
                    .toList());
        }
        return dto;
    }

    /**
     * The definitions of the entities, ordered by their position.
     */
    @NotNull
    public static List<PropertyDefinitionDTO> toDTOs(
            @NotNull final Collection<? extends PropertyDefinitionEntity> entities) {
        return entities.stream()
                .sorted(Comparator.comparingInt(PropertyDefinitionEntity::getPosition)
                        .thenComparing(PropertyDefinitionEntity::getName))
                .map(PropertyDefinitions::toDTO)
                .toList();
    }

    /**
     * Gives the definitions the position of their key in {@code keys}, which must contain the
     * keys of all definitions exactly once.
     *
     * @return the violations; positions are only changed if there are none
     */
    @NotNull
    public static List<APIErrorDetailDTO> reorder(
            @NotNull final Collection<? extends PropertyDefinitionEntity> definitions,
            @NotNull final List<String> keys) {
        final Set<String> current = new HashSet<>();
        definitions.forEach(definition -> current.add(definition.getKey()));
        if (keys.size() != current.size() || !current.equals(new HashSet<>(keys))) {
            return List.of(error(PROPERTY_ORDER_INVALID, "keys",
                    "The keys are not those of all properties, each once.", keys));
        }
        definitions.forEach(definition -> definition.setPosition(
                keys.indexOf(definition.getKey())));
        return List.of();
    }

    private static List<APIErrorDetailDTO> validateOptions(final List<SelectOptionDTO> options) {
        if (options == null || options.isEmpty()) {
            return List.of(error(PROPERTY_OPTIONS_INVALID, OPTIONS,
                    "The property has no options.", null));
        }
        final List<APIErrorDetailDTO> errors = new ArrayList<>();
        final Set<String> labels = new HashSet<>();
        final Set<String> values = new HashSet<>();
        for (int i = 0; i < options.size(); i++) {
            final SelectOptionDTO option = options.get(i);
            final String source = OPTIONS + "[" + i + "]";
            final String label = option.getLabel() == null ? "" : option.getLabel().trim();
            if (label.isEmpty()) {
                errors.add(error(PROPERTY_OPTIONS_INVALID, source + ".label",
                        "The option has no label.", null));
            } else if (!labels.add(label.toLowerCase(Locale.ROOT))) {
                errors.add(error(PROPERTY_OPTIONS_INVALID, source + ".label",
                        MessageFormat.format("The option \"{0}\" exists twice.", label), label));
            }
            if (option.getValue() != null && (option.getValue().isBlank()
                    || !values.add(option.getValue()))) {
                errors.add(error(PROPERTY_OPTIONS_INVALID, source + ".value",
                        "The option value is blank or not unique.", option.getValue()));
            }
        }
        return errors;
    }

    /**
     * An entity with the definition applied, to validate the default value against.
     */
    private static PropertyDefinitionEntity preview(final SavePropertyDefinitionDTO dto,
            final PropertyDefinitionEntity current) {
        final PropertyDefinitionEntity preview = new PropertyDefinitionEntity() {
        };
        preview.setKey(current == null ? keyOf(dto.getName()) : current.getKey());
        final SavePropertyDefinitionDTO withoutDefault = copyWithoutDefault(dto);
        apply(withoutDefault, preview);
        return preview;
    }

    private static SavePropertyDefinitionDTO copyWithoutDefault(
            final SavePropertyDefinitionDTO dto) {
        final SavePropertyDefinitionDTO copy = new SavePropertyDefinitionDTO();
        copy.setName(dto.getName());
        copy.setType(dto.getType());
        copy.setMin(dto.getMin());
        copy.setMax(dto.getMax());
        copy.setStep(dto.getStep());
        copy.setUnit(dto.getUnit());
        copy.setMaxLength(dto.getMaxLength());
        copy.setRows(dto.getRows());
        copy.setOptions(dto.getOptions());
        return copy;
    }

    private static Map<String, Object> settings(final SavePropertyDefinitionDTO dto) {
        final PropertyType type = dto.getType();
        final Map<String, Object> settings = new LinkedHashMap<>();
        if (type.isNumeric()) {
            putNumber(settings, MIN, dto.getMin());
            putNumber(settings, MAX, dto.getMax());
            putNumber(settings, STEP, dto.getStep());
            putIfPresent(settings, UNIT, blankToNull(dto.getUnit()));
        }
        if (type == PropertyType.TEXT) {
            putIfPresent(settings, MAX_LENGTH, dto.getMaxLength());
        }
        if (type == PropertyType.TEXTAREA) {
            putIfPresent(settings, ROWS, dto.getRows());
        }
        if (type.hasOptions()) {
            settings.put(OPTIONS, options(dto.getOptions()));
        }
        if (!PropertyValues.isEmpty(dto.getDefaultValue())) {
            settings.put(DEFAULT_VALUE, PropertyValues.normalizeValue(dto.getDefaultValue()));
        }
        return settings;
    }

    /**
     * The options as stored: given values are kept, new options get the slug of their label,
     * made unique with a number.
     */
    private static List<Map<String, Object>> options(final List<SelectOptionDTO> options) {
        final Set<String> used = new HashSet<>();
        options.stream()
                .map(SelectOptionDTO::getValue)
                .filter(value -> value != null && !value.isBlank())
                .forEach(used::add);
        final List<Map<String, Object>> stored = new ArrayList<>();
        for (final SelectOptionDTO option : options) {
            String value = option.getValue();
            if (value == null || value.isBlank()) {
                final String base = slug(option.getLabel(), "option");
                value = base;
                for (int i = 2; used.contains(value); i++) {
                    value = base + "-" + i;
                }
                used.add(value);
            }
            final Map<String, Object> entry = new LinkedHashMap<>();
            entry.put(OPTION_VALUE, value);
            entry.put(OPTION_LABEL, option.getLabel().trim());
            stored.add(entry);
        }
        return stored;
    }

    private static String slug(final String text, final String fallback) {
        final String slug = text == null ? "" : SLUGIFY.slugify(text);
        if (slug.isEmpty()) {
            return fallback;
        }
        return slug.length() > PropertyLimits.MAX_KEY_LENGTH
                ? slug.substring(0, PropertyLimits.MAX_KEY_LENGTH) : slug;
    }

    private static void putNumber(final Map<String, Object> settings, final String key,
            final BigDecimal value) {
        if (value != null) {
            settings.put(key, PropertyValues.normalizeValue(value));
        }
    }

    private static void putIfPresent(final Map<String, Object> settings, final String key,
            final Object value) {
        if (value != null) {
            settings.put(key, value);
        }
    }

    private static String blankToNull(final String text) {
        return text == null || text.isBlank() ? null : text.trim();
    }
}
