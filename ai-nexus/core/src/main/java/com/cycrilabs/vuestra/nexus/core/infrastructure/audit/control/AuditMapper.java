package com.cycrilabs.vuestra.nexus.core.infrastructure.audit.control;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.nexus.core.infrastructure.audit.entity.Audit;
import com.cycrilabs.vuestra.nexus.core.infrastructure.audit.entity.AuditDTO;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface AuditMapper {
    default Audit fromDTO(final AuditDTO dto) {
        final Audit audit = new Audit();
        audit.setInputTokenCount(dto.getResult().tokenUsage().inputTokenCount().intValue());
        audit.setOutputTokenCount(dto.getResult().tokenUsage().outputTokenCount().intValue());
        audit.setTotalTokenCount(dto.getResult().tokenUsage().totalTokenCount().intValue());
        audit.setFinishReason(dto.getResult().finishReason());
        audit.setInterfaceName("unknown");
        audit.setMethodName("unknown");
        return audit;
    }
}
