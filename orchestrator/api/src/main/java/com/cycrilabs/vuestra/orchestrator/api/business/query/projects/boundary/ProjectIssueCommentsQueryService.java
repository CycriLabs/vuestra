package com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary;

import jakarta.validation.Valid;

import com.cycrilabs.vuestra.comments.api.comments.entity.CommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CommentRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface ProjectIssueCommentsQueryService {
    ListDTO<CommentDTO> read(final String projectSlug, final String businessId,
            @Valid final CommentRequestDTO listRequestParamDTO) throws DataNotFoundException;
}
