package com.cycrilabs.vuestra.persons.core.floorplans.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person;

/**
 * A colleague a person marked as favourite.
 */
@Getter
@Setter
@Entity
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_favourite_colleague",
        columnNames = { "person_id", "colleague_id" }))
public class FavouriteColleague extends BaseEntity {
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "person_id",
            foreignKey = @ForeignKey(name = "fk_favourite_colleague_person"))
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Person person;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "colleague_id",
            foreignKey = @ForeignKey(name = "fk_favourite_colleague_colleague"))
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Person colleague;
}
