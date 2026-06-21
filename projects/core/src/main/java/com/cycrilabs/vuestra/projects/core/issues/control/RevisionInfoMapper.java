package com.cycrilabs.vuestra.projects.core.issues.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.projects.api.issues.entity.RevisionInfoDTO;
import com.cycrilabs.vuestra.projects.core.issues.entity.RevisionInfo;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface RevisionInfoMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "revisionDate" })
    RevisionInfoDTO toDTO(final RevisionInfo entity);
}
