package com.cycrilabs.vuestra.orchestrator.web.business.command.blog.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.blog.boundary.BlogCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.blog.boundary.PostCommentsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.blog.boundary.PostsCommandResource;

@RequiredArgsConstructor
@RequestScoped
public class BlogCommandResourceImpl implements BlogCommandResource {
    private final PostsCommandResource postsResource;
    private final PostCommentsCommandResource postCommentsResource;

    @Override
    public PostsCommandResource posts() {
        return postsResource;
    }

    @Override
    public PostCommentsCommandResource postComments() {
        return postCommentsResource;
    }
}
