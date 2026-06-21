package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.boundary;

import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.tags.entity.CreateTagDTO;
import com.cycrilabs.vuestra.accounting.api.tags.entity.TagDTO;
import com.cycrilabs.vuestra.accounting.api.tags.entity.UpdateTagDTO;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.TagsCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.CreateTagProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.UpdateTagProcess;

@RequiredArgsConstructor
@RequestScoped
public class TagsCommandServiceImpl implements TagsCommandService {
    private final ProcessStarter processStarter;

    @Override
    public ProcessResponseDTO<TagDTO> create(final ProcessRequestDTO<CreateTagDTO> request) {
        return processStarter.startProcess(CreateTagProcess.class, request);
    }

    @Override
    public ProcessResponseDTO<Void> update(final UUID id,
            final ProcessRequestDTO<UpdateTagDTO> request) {
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProcessConstants.ENTITY_ID, id)
        );
        return processStarter.startProcess(UpdateTagProcess.class, request, variables);
    }
}
