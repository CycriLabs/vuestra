package com.cycrilabs.vuestra.projects.api.issues.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IssueRevisionDTO {
    private IssueDTO issue;
    private RevisionInfoDTO revisionInfo;
    private RevisionType revisionType;
}
