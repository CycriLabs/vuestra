package com.cycrilabs.vuestra.attachments.api.folders.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

@Getter
@Setter
@NoArgsConstructor
public class DocumentFolderDTO extends BaseDTO {
    private UUID id;
    private String name;
    private UUID parentId;
    /**
     * Number of attachments directly in the folder that are not deleted.
     */
    private long documentCount;
}
