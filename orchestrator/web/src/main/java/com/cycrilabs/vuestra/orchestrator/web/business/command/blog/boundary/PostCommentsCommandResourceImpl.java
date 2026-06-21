package com.cycrilabs.vuestra.orchestrator.web.business.command.blog.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CreateCommentDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.blog.boundary.PostCommentsCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.blog.boundary.PostCommentsCommandResource;

@RequiredArgsConstructor
@RequestScoped
public class PostCommentsCommandResourceImpl implements PostCommentsCommandResource {
    private final PostCommentsCommandService service;

    @Override
    public ProcessResponseDTO<CommentDTO> create(final String slug,
            final ProcessRequestDTO<CreateCommentDTO> request) {
        return service.create(slug, request);
    }
}
