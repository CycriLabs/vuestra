package com.cycrilabs.vuestra.comments.api.comments.entity;

import lombok.NoArgsConstructor;

@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class Constants {
    /**
     * Specifies the maximum length of the content field for DTO and entity validation.
     */
    public static final int MAX_CONTENT_LENGTH = 512;
}
