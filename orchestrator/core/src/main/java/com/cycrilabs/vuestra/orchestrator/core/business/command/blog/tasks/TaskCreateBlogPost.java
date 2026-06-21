package com.cycrilabs.vuestra.orchestrator.core.business.command.blog.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.blog.api.posts.boundary.PostsService;
import com.cycrilabs.vuestra.blog.api.posts.entity.CreatePostDTO;
import com.cycrilabs.vuestra.blog.api.posts.entity.PostDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCreateBlogPost extends ServiceTask {
    private final PostsService postsService;

    @Override
    protected void execute() {
        final CreatePostDTO payload = generalVariableAccessor.getPayload(CreatePostDTO.class);
        final String creator = generalVariableAccessor.getCreator();
        payload.setCreator(creator);
        try {
            final PostDTO post = postsService.create(payload);
            generalVariableAccessor.setProcessResult(post);
        } catch (final DuplicateEntityKeyException e) {
            // TODO
        }
    }
}
