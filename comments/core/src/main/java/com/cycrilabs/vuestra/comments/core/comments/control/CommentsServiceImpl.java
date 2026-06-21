package com.cycrilabs.vuestra.comments.core.comments.control;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.comments.api.comments.boundary.CommentsService;
import com.cycrilabs.vuestra.comments.api.comments.entity.CommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CommentRequestDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CreateCommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.UpdateCommentDTO;
import com.cycrilabs.vuestra.comments.core.comments.boundary.CommentsRepository;
import com.cycrilabs.vuestra.comments.core.comments.entity.Comment;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class CommentsServiceImpl implements CommentsService {
    private final CommentMapper mapper;
    private final CommentsRepository repository;

    @Override
    public CommentDTO create(final CreateCommentDTO comment) throws DuplicateEntityKeyException {
        final Comment entity = mapper.fromDTO(comment);
        repository.persist(entity);
        return mapper.toDTO(entity);
    }

    @Override
    public CommentDTO read(final UUID id) throws DataNotFoundException {
        final Comment entity = findComment(id);
        return mapper.toDTO(entity);
    }

    @Override
    public ListDTO<CommentDTO> read(final CommentRequestDTO commentRequest) {
        final List<CommentDTO> entities = repository.findAll(commentRequest)
                .map(mapper::toDTO)
                .toList();
        final Long entitiesCount = repository.count(commentRequest);
        return new ListDTO<>(entities, entitiesCount);
    }

    @Override
    public void update(final UUID id, final UpdateCommentDTO comment) throws DataNotFoundException {
        final Comment entity = findComment(id);
        mapper.patchDTO(comment, entity);
    }

    @Override
    public void delete(final UUID id) throws DataNotFoundException {
        final Comment entity = findComment(id);
        entity.setDeleted(true);
    }

    private Comment findComment(final UUID id) throws DataNotFoundException {
        final Comment entity = repository.findById(id);
        if (entity == null || entity.isDeleted()) {
            throw new DataNotFoundException("Comment", id.toString());
        }
        return entity;
    }
}
