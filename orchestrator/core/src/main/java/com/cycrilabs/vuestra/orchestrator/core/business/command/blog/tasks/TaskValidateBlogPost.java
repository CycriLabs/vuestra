package com.cycrilabs.vuestra.orchestrator.core.business.command.blog.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.blog.api.posts.boundary.PostsService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.blog.entity.BlogProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskValidateBlogPost extends ServiceTask {
    private final PostsService postsService;

    @Override
    protected void execute() {
        final String slug = getVariable(BlogProcessConstants.BLOG_POST_SLUG, String.class);
        try {
            postsService.read(slug);
        } catch (final DataNotFoundException e) {
            // TODO
        }
    }
}
