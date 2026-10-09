package com.cycrilabs.vuestra.notes.core.notebooks.entity;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

@Getter
@Setter
@Entity
@Table(name = "notebooks")
public class Notebook extends BaseEntity {
    @NotNull
    private String name;
    private String color;
    private String icon;
    private UUID parentId;
    private int orderIndex;
}
