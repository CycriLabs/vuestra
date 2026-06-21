package com.cycrilabs.vuestra.jpa.ext.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.UuidGenerator;

/**
 * Base class for all entities.
 */
@Getter
@Setter
@MappedSuperclass
public class BaseEntity {
    /**
     * Unique identifier of the entity.
     */
    @Id
    @UuidGenerator(style = UuidGenerator.Style.AUTO)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    /**
     * Creator of the entity.
     */
    private String creator;
    /**
     * Creation time of the entity.
     */
    private LocalDateTime created;
    /**
     * Last update of the entity.
     */
    private LocalDateTime updated;

    /**
     * Set creation and update time before persisting.
     */
    @PrePersist
    protected void prePersist() {
        created = LocalDateTime.now();
        updated = LocalDateTime.now();
    }

    /**
     * Set update time before updating.
     */
    @PreUpdate
    protected void preUpdate() {
        updated = LocalDateTime.now();
    }
}
