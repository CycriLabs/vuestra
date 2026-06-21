package com.cycrilabs.vuestra.orchestrator.api.business.query.blog.boundary;

import jakarta.validation.Valid;

import com.cycrilabs.vuestra.comments.api.comments.entity.CommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CommentRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface PostCommentsQueryService {
    ListDTO<CommentDTO> read(final String slug, @Valid final CommentRequestDTO listRequestParamDTO)
            throws DataNotFoundException;
}
