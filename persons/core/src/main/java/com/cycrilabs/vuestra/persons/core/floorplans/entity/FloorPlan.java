package com.cycrilabs.vuestra.persons.core.floorplans.entity;

import java.util.List;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

@Getter
@Setter
@Entity
public class FloorPlan extends BaseEntity {
    @NotBlank
    @Column(nullable = false)
    private String officeName;

    @NotBlank
    @Column(nullable = false)
    private String buildingReference;

    @Column
    private String backgroundImageUrl;

    @NotNull
    @Column(nullable = false)
    private UUID organizationId;

    @OneToMany(mappedBy = "floorPlan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Desk> desks;
}
