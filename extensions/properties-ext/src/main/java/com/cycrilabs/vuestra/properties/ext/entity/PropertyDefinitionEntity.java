package com.cycrilabs.vuestra.properties.ext.entity;

import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.MappedSuperclass;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

import lombok.Getter;
import lombok.Setter;

/**
 * Columns of a property definition. Modules extend it with their own table and owner, e.g. an
 * organization and the entity type, and make the key unique per owner. The type-specific
 * settings and the default value are stored as JSON in {@link #settings}; see
 * {@link com.cycrilabs.vuestra.properties.ext.control.PropertyDefinitions} to read and write
 * them.
 */
@Getter
@Setter
@MappedSuperclass
public abstract class PropertyDefinitionEntity extends BaseEntity {
    public static final String COLUMN_KEY = "property_key";

    @NotBlank
    @Column(name = COLUMN_KEY)
    private String key;
    @NotBlank
    private String name;
    private String description;
    @NotNull
    @Enumerated(EnumType.STRING)
    private PropertyType type;
    private boolean required;
    private String placeholder;
    private int position;
    /**
     * Type-specific settings ({@code min}, {@code max}, {@code step}, {@code unit},
     * {@code maxLength}, {@code rows}, {@code options}) and the {@code defaultValue}.
     */
    @NotNull
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> settings = new LinkedHashMap<>();
}
