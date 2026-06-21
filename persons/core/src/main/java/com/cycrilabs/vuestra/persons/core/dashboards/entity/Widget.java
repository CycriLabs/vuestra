package com.cycrilabs.vuestra.persons.core.dashboards.entity;

import java.io.Serializable;
import java.util.Map;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

@Getter
@Setter
@Entity
public class Widget extends BaseEntity {
    public static final String COLUMN_DASHBOARD_ID = "dashboard_id";

    @NotBlank
    @Column(nullable = false)
    private String type;
    @NotNull
    @Min(0)
    @Max(11)
    @Column(nullable = false)
    private Integer x;
    @NotNull
    @Min(0)
    @Column(nullable = false)
    private Integer y;
    @NotNull
    @Min(1)
    @Max(12)
    @Column(nullable = false)
    private Integer w;
    @NotNull
    @Min(1)
    @Column(nullable = false)
    private Integer h;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Serializable> config;
    @NotNull
    @ManyToOne
    @JoinColumn(name = COLUMN_DASHBOARD_ID,
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_dashboard"))
    private Dashboard dashboard;
}
