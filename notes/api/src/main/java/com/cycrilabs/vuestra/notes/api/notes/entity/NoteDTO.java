package com.cycrilabs.vuestra.notes.api.notes.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

@Getter
@Setter
@NoArgsConstructor
public class NoteDTO extends BaseDTO {
    /**
     * Internal unique identifier of the note. Can be used to reference the note in the
     * system.
     */
    private UUID id;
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
