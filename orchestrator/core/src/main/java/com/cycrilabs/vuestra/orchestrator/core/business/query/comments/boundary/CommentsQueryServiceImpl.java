package com.cycrilabs.vuestra.orchestrator.core.business.query.comments.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.comments.api.comments.boundary.CommentsService;
import com.cycrilabs.vuestra.comments.api.comments.entity.CommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CommentRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.comments.boundary.CommentsQueryService;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class CommentsQueryServiceImpl implements CommentsQueryService {
    private final CommentsService commentsService;

    @Override
    public CommentDTO read(final UUID id) throws DataNotFoundException {
        return commentsService.read(id);
    }

    @Override
    public ListDTO<CommentDTO> read(final CommentRequestDTO listRequestParam) {
        return commentsService.read(listRequestParam);
    }
}
