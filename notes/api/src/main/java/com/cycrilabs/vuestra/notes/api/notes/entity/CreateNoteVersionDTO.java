package com.cycrilabs.vuestra.notes.api.notes.entity;

import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateNoteVersionDTO {
    /**
     * Optional label of the version, e.g. "Before rewrite".
     */
    @Size(max = 255)
    private String label;
}
