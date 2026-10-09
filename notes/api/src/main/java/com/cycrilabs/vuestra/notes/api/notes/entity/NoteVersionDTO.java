package com.cycrilabs.vuestra.notes.api.notes.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class NoteVersionDTO extends NoteVersionSummaryDTO {
    private String content;
    private String body;
}
