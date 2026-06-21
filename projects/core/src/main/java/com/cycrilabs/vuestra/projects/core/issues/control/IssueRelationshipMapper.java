package com.cycrilabs.vuestra.projects.core.issues.control;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.projects.api.issues.entity.IssueRelationshipDTO;
import com.cycrilabs.vuestra.projects.core.issues.entity.IssueRelationship;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI, uses = { IssueMapper.class })
public interface IssueRelationshipMapper {
    IssueRelationshipDTO toDTO(final IssueRelationship entity);
}
