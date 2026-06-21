package com.cycrilabs.vuestra.orchestrator.web.business.command.blog.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.blog.api.posts.entity.CreatePostDTO;
import com.cycrilabs.vuestra.blog.api.posts.entity.PostDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.blog.boundary.PostsCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.blog.boundary.PostsCommandResource;

@RequiredArgsConstructor
@RequestScoped
public class PostsCommandResourceImpl implements PostsCommandResource {
    private final PostsCommandService service;

    @Override
    public ProcessResponseDTO<PostDTO> create(final ProcessRequestDTO<CreatePostDTO> request) {
        return service.create(request);
    }
}
