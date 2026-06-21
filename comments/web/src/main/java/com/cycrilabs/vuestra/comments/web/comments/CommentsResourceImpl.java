package com.cycrilabs.vuestra.comments.web.comments;

import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.comments.api.comments.boundary.CommentsService;
import com.cycrilabs.vuestra.comments.api.comments.entity.CommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CommentRequestDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CreateCommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.UpdateCommentDTO;
import com.cycrilabs.vuestra.comments.client.rest.comments.boundary.CommentsResource;
import com.cycrilabs.vuestra.comments.client.rest.comments.entity.CommentRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

@Transactional
@RequiredArgsConstructor
@RequestScoped
public class CommentsResourceImpl implements CommentsResource {
    private final CommentsService controller;

    @Override
    public CommentDTO create(final CreateCommentDTO comment) {
        try {
            return controller.create(comment);
        } catch (final DuplicateEntityKeyException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public CommentDTO read(final UUID id) {
        try {
            return controller.read(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public ListDTO<CommentDTO> read(final CommentRequestParamDTO commentRequestParam) {
        return controller.read(CommentRequestDTO.builder()
                .businessIdentifier(commentRequestParam.getBusinessIdentifier())
                .businessType(commentRequestParam.getBusinessType())
                .relatedEntityBusinessIdentifier(
                        commentRequestParam.getRelatedEntityBusinessIdentifier())
                .relatedEntityBusinessType(commentRequestParam.getRelatedEntityBusinessType())
                .top(commentRequestParam.getTop())
                .skip(commentRequestParam.getSkip())
                .sort(commentRequestParam.getSort()
                        .stream()
                        .map(sort -> SortRequestDTO.builder()
                                .field(sort.getField())
                                .order(sort.getOrder())
                                .build())
                        .collect(Collectors.toSet()))
                .build());
    }

    @Override
    public Response update(final UUID id, final UpdateCommentDTO comment) {
        try {
            controller.update(id, comment);
            return Response.noContent()
                    .build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage(), e);
        }
    }

    @Override
    public Response delete(final UUID id) {
        try {
            controller.delete(id);
            return Response.noContent()
                    .build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage(), e);
        }
    }
}
