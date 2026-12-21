package com.cycrilabs.vuestra.orchestrator.core.business.command.blog.boundary;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.blog.api.permissions.BlogPermissions;
import com.cycrilabs.vuestra.blog.api.posts.entity.CreatePostDTO;
import com.cycrilabs.vuestra.blog.api.posts.entity.PostDTO;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.blog.boundary.PostsCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.blog.control.CreateBlogPostProcess;

@RequiredArgsConstructor
@RequestScoped
public class PostsCommandServiceImpl implements PostsCommandService {
    private final ProcessStarter processStarter;

    @RolesAllowed(BlogPermissions.POSTS_CREATE)
    @Override
    public ProcessResponseDTO<PostDTO> create(final ProcessRequestDTO<CreatePostDTO> request) {
        return processStarter.startProcess(CreateBlogPostProcess.class, request);
    }
}
