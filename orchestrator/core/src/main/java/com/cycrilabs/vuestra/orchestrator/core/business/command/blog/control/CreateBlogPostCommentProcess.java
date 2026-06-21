package com.cycrilabs.vuestra.orchestrator.core.business.command.blog.control;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;
import com.cycrilabs.vuestra.comments.api.comments.entity.CommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CreateCommentDTO;
import com.cycrilabs.vuestra.utility.json.JsonUtil;

@RequestScoped
public class CreateBlogPostCommentProcess extends BpmnProcess<CreateCommentDTO, CommentDTO> {
    public static final String BPMN_PROCESS_ID = "create-blog-post-comment";

    @Override
    public String getProcessId() {
        return BPMN_PROCESS_ID;
    }

    @Override
    public CommentDTO createResponseData(final ProcessInstanceResult processResult) {
        final Map<String, Object> variables = processResult.getVariablesAsMap();
        return JsonUtil.fromJson(variables.get(ProcessConstants.PROCESS_RESULT).toString(),
                CommentDTO.class);
    }
}
