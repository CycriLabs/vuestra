package com.cycrilabs.vuestra.orchestrator.api.business.command.blog.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.blog.api.posts.entity.CreatePostDTO;
import com.cycrilabs.vuestra.blog.api.posts.entity.PostDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

public interface PostsCommandService {
    ProcessResponseDTO<PostDTO> create(@NotNull @Valid final ProcessRequestDTO<CreatePostDTO> post);
}
