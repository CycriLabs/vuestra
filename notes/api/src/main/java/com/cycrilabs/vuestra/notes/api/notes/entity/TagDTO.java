package com.cycrilabs.vuestra.notes.api.notes.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TagDTO {
    private String name;
    /**
     * Number of notes using the tag.
     */
    private long count;
}
