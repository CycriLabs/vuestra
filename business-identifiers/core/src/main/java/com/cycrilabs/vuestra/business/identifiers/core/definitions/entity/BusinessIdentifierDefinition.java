package com.cycrilabs.vuestra.business.identifiers.core.definitions.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.business.identifiers.api.definitions.entity.CreateBusinessIdentifierDefinitionDTO;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

@Getter
@Setter
@Entity
@Table(indexes = @Index(name = "pid_index", columnList = "patternId", unique = true))
@NamedQuery(name = BusinessIdentifierDefinition.FIND_BY_PATTERN_ID,
        query = "SELECT b FROM BusinessIdentifierDefinition b WHERE b.patternId = :"
                + BusinessIdentifierDefinition.COLUMN_PATTERN_ID)
public class BusinessIdentifierDefinition extends BaseEntity {
    public static final String FIND_BY_PATTERN_ID = "BusinessIdentifierDefinition.findByPatternId";

    public static final String COLUMN_PATTERN_ID = "patternId";

    @NotBlank
    @Column(length = CreateBusinessIdentifierDefinitionDTO.MAX_ID_LENGTH)
    private String patternId;
    @NotBlank
    @Column(length = CreateBusinessIdentifierDefinitionDTO.MAX_IDENTIFIER_LENGTH)
    private String pattern;
    private double start;
    private double step;
    private String format;
    private boolean deleted;
}
