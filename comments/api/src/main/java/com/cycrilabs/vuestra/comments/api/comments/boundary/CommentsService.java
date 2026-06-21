package com.cycrilabs.vuestra.comments.api.comments.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.comments.api.comments.entity.CommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CommentRequestDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CreateCommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.UpdateCommentDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

public interface CommentsService {
    CommentDTO create(final CreateCommentDTO comment) throws DuplicateEntityKeyException;

    CommentDTO read(final UUID id) throws DataNotFoundException;

    ListDTO<CommentDTO> read(final CommentRequestDTO commentRequest);

    void update(final UUID id, final UpdateCommentDTO comment) throws DataNotFoundException;

    void delete(final UUID id) throws DataNotFoundException;
}
