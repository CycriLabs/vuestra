package com.cycrilabs.vuestra.orchestrator.web.business.query.blog.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.blog.boundary.BlogQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.blog.boundary.PostCommentsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.blog.boundary.PostsQueryResource;

@RequiredArgsConstructor
@RequestScoped
public class BlogQueryResourceImpl implements BlogQueryResource {
    private final PostsQueryResource postsResource;
    private final PostCommentsQueryResource postCommentsResource;

    @Override
    public PostsQueryResource posts() {
        return postsResource;
    }

    @Override
    public PostCommentsQueryResource postComments() {
        return postCommentsResource;
    }
}
