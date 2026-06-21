package com.cycrilabs.vuestra.projects.core.issues.control;

import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.projects.api.issues.entity.IssueRevisionDTO;
import com.cycrilabs.vuestra.projects.core.issues.entity.IssueRevision;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI,
        uses = { IssueMapper.class, RevisionInfoMapper.class },
        injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface IssueRevisionMapper {
    IssueRevisionDTO toDTO(final IssueRevision entity);
}
