package com.cycrilabs.vuestra.orchestrator.web.business.query.blog.boundary;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.blog.api.posts.entity.PostDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.blog.boundary.PostsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.blog.boundary.PostsQueryResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class PostsQueryResourceImpl implements PostsQueryResource {
    private final PostsQueryService service;

    @Override
    public ListDTO<PostDTO> read(final ListRequestParamDTO listRequestParam) {
        return service.read(PageRequestDTO.builder()
                // TODO
                .build());
    }

    @Override
    public PostDTO read(final String slug) {
        try {
            return service.read(slug);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }
}
