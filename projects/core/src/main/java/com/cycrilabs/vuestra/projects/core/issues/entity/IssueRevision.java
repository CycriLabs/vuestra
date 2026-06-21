package com.cycrilabs.vuestra.projects.core.issues.entity;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.envers.RevisionType;

@Getter
@Setter
public class IssueRevision {
    private Issue issue;
    private RevisionInfo revisionInfo;
    private RevisionType revisionType;
}
