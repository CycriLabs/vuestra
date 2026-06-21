package com.cycrilabs.vuestra.projects.api.issues.entity;

import lombok.NoArgsConstructor;

@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class Constants {
    /**
     * Specifies the maximum length of the business id field for DTO and entity validation.
     */
    public static final int MAX_IDENTIFIER_LENGTH = 512;
}
