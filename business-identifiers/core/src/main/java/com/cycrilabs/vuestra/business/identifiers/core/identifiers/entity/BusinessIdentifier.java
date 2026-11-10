package com.cycrilabs.vuestra.business.identifiers.core.identifiers.entity;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.MapsId;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToOne;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.business.identifiers.core.definitions.entity.BusinessIdentifierDefinition;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

@Getter
@Setter
@Entity
@NamedQuery(name = BusinessIdentifier.FIND_BY_ID,
        query = "SELECT b FROM BusinessIdentifier b WHERE b.id = :" + BusinessIdentifier.COLUMN_ID)
public class BusinessIdentifier extends BaseEntity {
    public static final String FIND_BY_ID = "BusinessIdentifier.findById";

    public static final String COLUMN_ID = "id";

    /**
     * The last number handed out.
     */
    private long last;
    /**
     * The date parts of the last identifier; the number restarts when they change.
     */
    private String period;
    /**
     * Creation date of the last identifier.
     */
    private LocalDate issued;
    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    private BusinessIdentifierDefinition businessIdentifierDefinition;
}
