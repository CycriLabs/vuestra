package com.cycrilabs.vuestra.projects.api.issues.entity;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

@Getter
@Setter
public class IssueRelationshipDTO extends BaseDTO {
    private String id;
    private IssueRelationshipType type;
    private IssueDTO sourceIssue;
    private IssueDTO targetIssue;
}
