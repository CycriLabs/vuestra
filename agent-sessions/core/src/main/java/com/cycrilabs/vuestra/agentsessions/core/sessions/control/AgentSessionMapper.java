package com.cycrilabs.vuestra.agentsessions.core.sessions.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionLinkDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.StoreAgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSession;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSessionLink;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface AgentSessionMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "ownership", "aclEntries" })
    @Mapping(target = "ownerType", source = "ownership.ownerType")
    @Mapping(target = "ownerId", source = "ownership.ownerId")
    @Mapping(target = "myPermission", ignore = true)
    AgentSessionDTO toDTO(final AgentSession entity);

    @BeanMapping(ignoreUnmappedSourceProperties = { "id", "creator", "created", "updated",
            "session" })
    AgentSessionLinkDTO toDTO(final AgentSessionLink entity);

    /**
     * Replace the metadata of the session, also with missing values. The links are replaced
     * separately; what identifies the session and its access stay.
     */
    @BeanMapping(ignoreUnmappedSourceProperties = { "externalId", "links" })
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "creator", ignore = true)
    @Mapping(target = "created", ignore = true)
    @Mapping(target = "updated", ignore = true)
    @Mapping(target = "externalId", ignore = true)
    @Mapping(target = "links", ignore = true)
    @Mapping(target = "ownership", ignore = true)
    @Mapping(target = "visibility", ignore = true)
    @Mapping(target = "aclEntries", ignore = true)
    void replaceMetadata(final StoreAgentSessionDTO dto, @MappingTarget final AgentSession entity);
}
