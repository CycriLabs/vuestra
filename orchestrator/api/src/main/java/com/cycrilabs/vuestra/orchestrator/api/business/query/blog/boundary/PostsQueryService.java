package com.cycrilabs.vuestra.orchestrator.api.business.query.blog.boundary;

import jakarta.validation.Valid;

import com.cycrilabs.vuestra.blog.api.posts.entity.PostDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface PostsQueryService {
    ListDTO<PostDTO> read(@Valid final PageRequestDTO listRequestParam);

    PostDTO read(final String slug) throws DataNotFoundException;
}
