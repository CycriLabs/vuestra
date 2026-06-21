package com.cycrilabs.vuestra.orchestrator.api.business.query.comments.boundary;

import java.util.UUID;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.comments.api.comments.entity.CommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CommentRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface CommentsQueryService {
    CommentDTO read(final @NotNull UUID id) throws DataNotFoundException;

    ListDTO<CommentDTO> read(@Valid final CommentRequestDTO listRequestParam);
}
