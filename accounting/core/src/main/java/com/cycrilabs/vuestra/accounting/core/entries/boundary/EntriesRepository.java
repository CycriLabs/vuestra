package com.cycrilabs.vuestra.accounting.core.entries.boundary;

import java.text.MessageFormat;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import com.cycrilabs.vuestra.accounting.core.entries.entity.Entry;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.hibernate.orm.PersistenceUnit;

@ApplicationScoped
public class EntriesRepository {
    @Inject
    @PersistenceUnit("accounting")
    EntityManager entityManager;

    /**
     * Finds an entry of any type, i.e. a transaction, a valuation or a trade.
     */
    public Entry findById(final UUID id) throws DataNotFoundException {
        final Entry entity = entityManager.find(Entry.class, id);
        if (entity == null) {
            throw new DataNotFoundException(
                    MessageFormat.format("No entry with given ID \"{0}\" found", id));
        }
        return entity;
    }
}
