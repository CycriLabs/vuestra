package com.cycrilabs.vuestra.agentsessions.core.sessions.control;

import java.util.List;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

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
    @Mapping(target = "parentId", ignore = true)
    AgentSessionDTO toDTO(final AgentSession entity);

    @BeanMapping(ignoreUnmappedSourceProperties = { "id", "creator", "created", "updated",
            "session", "origin" })
    AgentSessionLinkDTO toDTO(final AgentSessionLink entity);

    /**
     * The links without those that users have removed.
     */
    default List<AgentSessionLinkDTO> toVisibleDTOs(final List<AgentSessionLink> links) {
        return links.stream()
                .filter(link -> link.getOrigin().isVisible())
                .map(this::toDTO)
                .toList();
    }

    /**
     * Replace the metadata of the session, also with missing values; blank ones count as missing.
     * The links are stored separately; what identifies the session and its access stay.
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
    @Mapping(target = "toolVersion", qualifiedByName = "blankToNull")
    @Mapping(target = "agentRole", qualifiedByName = "blankToNull")
    @Mapping(target = "projectSlug", qualifiedByName = "blankToNull")
    @Mapping(target = "repository", qualifiedByName = "blankToNull")
    @Mapping(target = "branch", qualifiedByName = "blankToNull")
    @Mapping(target = "model", qualifiedByName = "blankToNull")
    @Mapping(target = "handoffSummary", qualifiedByName = "blankToNull")
    @Mapping(target = "parentExternalId", qualifiedByName = "blankToNull")
    void replaceMetadata(final StoreAgentSessionDTO dto, @MappingTarget final AgentSession entity);

    @Named("blankToNull")
    static String blankToNull(final String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
