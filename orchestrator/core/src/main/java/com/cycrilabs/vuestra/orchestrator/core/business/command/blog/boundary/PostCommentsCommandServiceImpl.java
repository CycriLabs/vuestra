package com.cycrilabs.vuestra.orchestrator.core.business.command.blog.boundary;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CreateCommentDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.blog.boundary.PostCommentsCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.blog.control.CreateBlogPostCommentProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.blog.entity.BlogProcessConstants;

@RequiredArgsConstructor
@RequestScoped
public class PostCommentsCommandServiceImpl implements PostCommentsCommandService {
    private final ProcessStarter processStarter;

    @Override
    public ProcessResponseDTO<CommentDTO> create(final String slug,
            final ProcessRequestDTO<CreateCommentDTO> request) {
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(BlogProcessConstants.BLOG_POST_SLUG, slug)
        );
        return processStarter.startProcess(CreateBlogPostCommentProcess.class, request, variables);
    }
}
