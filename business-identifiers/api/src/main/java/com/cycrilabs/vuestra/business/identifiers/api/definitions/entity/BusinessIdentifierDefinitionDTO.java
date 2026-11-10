package com.cycrilabs.vuestra.business.identifiers.api.definitions.entity;

import java.time.LocalDateTime;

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
    private LocalDateTime created;
    private LocalDateTime updated;
}
