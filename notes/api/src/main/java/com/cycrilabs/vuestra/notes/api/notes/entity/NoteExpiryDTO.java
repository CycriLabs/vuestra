package com.cycrilabs.vuestra.notes.api.notes.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Result of moving the expired scratch notes to the trash.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NoteExpiryDTO {
    /**
     * Number of notes moved to the trash.
     */
    private int expired;
}
