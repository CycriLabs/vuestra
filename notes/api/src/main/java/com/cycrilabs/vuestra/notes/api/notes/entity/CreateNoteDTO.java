package com.cycrilabs.vuestra.notes.api.notes.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateNoteDTO {
    /**
     * Each note can have a name that is freely chosen by the user.
     */
    @NotBlank
    private String name;
    private int orderIndex;
    private String content;
    @NotNull
    private NoteStatus status;
    private String businessModule;
    private String businessType;
    private String businessIdentifier;
}
