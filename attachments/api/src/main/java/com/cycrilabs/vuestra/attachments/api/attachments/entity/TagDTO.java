package com.cycrilabs.vuestra.attachments.api.attachments.entity;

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
     * Number of attachments using the tag.
     */
    private long count;
}
