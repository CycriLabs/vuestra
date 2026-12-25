package com.cycrilabs.vuestra.business.identifiers.api.definitions.entity;

import java.time.Instant;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BusinessIdentifierDefinitionDTO {
    private String patternId;
    private String pattern;
    private long start = 0;
    private long step = 1;
    private String format;
    private String creator;
    private Instant created;
    private Instant updated;
}
