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
 * The personal calendar feed of a person, a subscription URL with the desk bookings of the
 * person that is secured by a random token. Only the hash of the token is stored.
 */
@Getter
@Setter
@Entity
@Table(uniqueConstraints = {
        @UniqueConstraint(name = "uk_calendar_feed_person", columnNames = "person_id"),
        @UniqueConstraint(name = "uk_calendar_feed_token_hash", columnNames = "token_hash")
})
public class CalendarFeed extends BaseEntity {
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "person_id", foreignKey = @ForeignKey(name = "fk_calendar_feed_person"))
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Person person;
    /**
     * SHA-256 hash of the token, hex encoded.
     */
    @NotNull
    private String tokenHash;
}
