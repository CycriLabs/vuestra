package com.cycrilabs.vuestra.agentsessions.api.files.entity;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Describes all files of a session, in the order in which their contents are uploaded.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StoreAgentSessionFilesDTO {
    /**
     * Maximum size of all files of a session together in bytes (100 MB).
     */
    public static final long MAX_TOTAL_SIZE = 100L * 1024 * 1024;

    private List<StoreAgentSessionFileDTO> files;
}
