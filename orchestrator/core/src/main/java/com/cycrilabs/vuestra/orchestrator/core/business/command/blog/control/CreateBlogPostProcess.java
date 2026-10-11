package com.cycrilabs.vuestra.orchestrator.core.business.command.blog.control;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.blog.api.posts.entity.CreatePostDTO;
import com.cycrilabs.vuestra.blog.api.posts.entity.PostDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;

@RequestScoped
public class CreateBlogPostProcess extends BpmnProcess<CreatePostDTO, PostDTO> {
    public static final String BPMN_PROCESS_ID = "create-blog-post";

    @Override
    public String getProcessId() {
        return BPMN_PROCESS_ID;
    }

    @Override
    public PostDTO createResponseData(final ProcessInstanceResult processResult) {
        final Map<String, Object> variables = processResult.getVariablesAsMap();
        return processVariableConverter.deserialize(variables.get(ProcessConstants.PROCESS_RESULT),
                PostDTO.class);
    }
}
