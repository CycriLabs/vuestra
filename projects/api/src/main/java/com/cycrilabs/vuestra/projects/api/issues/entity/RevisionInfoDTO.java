package com.cycrilabs.vuestra.projects.api.issues.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RevisionInfoDTO {
    private int id;
    private long timestamp;
    private String modifier;
}
