package com.cycrilabs.vuestra.agentsessions.core.files.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.agentsessions.api.files.entity.AgentSessionFileDTO;
import com.cycrilabs.vuestra.agentsessions.core.files.entity.AgentSessionFile;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface AgentSessionFileMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "creator", "created", "updated", "session",
            "content" })
    AgentSessionFileDTO toDTO(final AgentSessionFile entity);
}
