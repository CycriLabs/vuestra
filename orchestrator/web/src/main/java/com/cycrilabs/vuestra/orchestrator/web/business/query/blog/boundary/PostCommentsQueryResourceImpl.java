package com.cycrilabs.vuestra.orchestrator.web.business.query.blog.boundary;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.comments.api.comments.entity.CommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CommentRequestDTO;
import com.cycrilabs.vuestra.comments.client.rest.comments.entity.CommentRequestParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.orchestrator.api.business.query.blog.boundary.PostCommentsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.blog.boundary.PostCommentsQueryResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class PostCommentsQueryResourceImpl implements PostCommentsQueryResource {
    private final PostCommentsQueryService service;

    @Override
    public ListDTO<CommentDTO> read(final String slug,
            final CommentRequestParamDTO requestParams) {
        try {
            return service.read(slug,
                    ListRequestParamMapper.apply(CommentRequestDTO.builder(), requestParams)
                            .businessType(requestParams.getBusinessType())
                            .businessIdentifier(requestParams.getBusinessIdentifier())
                            .relatedEntityBusinessType(requestParams.getRelatedEntityBusinessType())
                            .relatedEntityBusinessIdentifier(
                                    requestParams.getRelatedEntityBusinessIdentifier())
                            .build());
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }
}
