package com.cycrilabs.vuestra.orchestrator.web.business.query.comments.boundary;

import java.util.UUID;
import java.util.stream.Collectors;
import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import com.cycrilabs.vuestra.comments.api.comments.entity.CommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CommentRequestDTO;
import com.cycrilabs.vuestra.comments.client.rest.comments.entity.CommentRequestParamDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.comments.boundary.CommentsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.comments.boundary.CommentsQueryResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RequestScoped
public class CommentsQueryResourceImpl implements CommentsQueryResource {
    private final CommentsQueryService service;

    @Override
    public CommentDTO read(final UUID id) {
        try {
            return service.read(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public ListDTO<CommentDTO> read(final CommentRequestParamDTO listRequestParam) {
        return service.read(CommentRequestDTO.builder()
                .businessType(listRequestParam.getBusinessType())
                .businessIdentifier(listRequestParam.getBusinessIdentifier())
                .relatedEntityBusinessType(listRequestParam.getRelatedEntityBusinessType())
                .relatedEntityBusinessIdentifier(listRequestParam.getRelatedEntityBusinessIdentifier())
                .top(listRequestParam.getTop())
                .skip(listRequestParam.getSkip())
                .sort(listRequestParam.getSort()
                        .stream()
                        .map(sort -> SortRequestDTO.builder()
                                .field(sort.getField())
                                .order(sort.getOrder())
                                .build())
                        .collect(Collectors.toSet()))
                .build());
    }
}
