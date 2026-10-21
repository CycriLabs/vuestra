package com.cycrilabs.vuestra.orchestrator.api.business.command.projects.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateProjectAttachmentDTO {
    /**
     * Name shown for the attachment; defaults to the name of the uploaded file.
     */
    private String displayName;
}
