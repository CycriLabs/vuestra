package com.cycrilabs.vuestra.orchestrator.core.business.query.blog.boundary;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.blog.api.posts.boundary.PostsService;
import com.cycrilabs.vuestra.blog.api.posts.entity.PostDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.blog.boundary.PostsQueryService;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RequestScoped
public class PostsQueryServiceImpl implements PostsQueryService {
    private final PostsService service;

    @Override
    public ListDTO<PostDTO> read(final PageRequestDTO listRequestParam) {
        return service.read(listRequestParam);
    }

    @Override
    public PostDTO read(final String slug) throws DataNotFoundException {
        return service.read(slug);
    }
}
