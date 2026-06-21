package com.cycrilabs.vuestra.notes.api.notes.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateNoteDTO {
    /**
     * Each note can have a name that is freely chosen by the user.
     */
    private String name;
    private int orderIndex;
    private String content;
    private NoteStatus status;
    private String businessModule;
    private String businessType;
    private String businessIdentifier;
}
