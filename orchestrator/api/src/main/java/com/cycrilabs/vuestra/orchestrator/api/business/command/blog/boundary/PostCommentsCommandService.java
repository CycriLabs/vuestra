package com.cycrilabs.vuestra.orchestrator.api.business.command.blog.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CreateCommentDTO;

public interface PostCommentsCommandService {
    ProcessResponseDTO<CommentDTO> create(final String slug,
            @NotNull @Valid final ProcessRequestDTO<CreateCommentDTO> comment);
}
