package com.cycrilabs.vuestra.blog.web.posts.boundary;

import java.util.stream.Collectors;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.blog.api.posts.boundary.PostsService;
import com.cycrilabs.vuestra.blog.api.posts.entity.CreatePostDTO;
import com.cycrilabs.vuestra.blog.api.posts.entity.PostDTO;
import com.cycrilabs.vuestra.blog.client.rest.posts.boundary.PostsResource;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

@RequiredArgsConstructor
@RequestScoped
public class PostsResourceImpl implements PostsResource {
    private final PostsService postsController;

    @RolesAllowed("posts-create")
    @Override
    public PostDTO create(final CreatePostDTO post) {
        try {
            return postsController.create(post);
        } catch (final DuplicateEntityKeyException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public ListDTO<PostDTO> read(final ListRequestParamDTO params) {
        return postsController.read(PageRequestDTO.builder()
                .top(params.getTop())
                .skip(params.getSkip())
                .sort(params.getSort()
                        .stream()
                        .map(sort -> SortRequestDTO.builder()
                                .field(sort.getField())
                                .order(sort.getOrder())
                                .build())
                        .collect(Collectors.toSet()))
                .build());
    }

    @Override
    public PostDTO read(final String slug) {
        try {
            return postsController.read(slug);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }
}
