package com.cycrilabs.vuestra.blog.web;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.blog.client.rest.Resources;
import com.cycrilabs.vuestra.blog.client.rest.posts.boundary.PostsResource;

@RequiredArgsConstructor
@RequestScoped
public class ResourcesImpl implements Resources {
    private final PostsResource postsResource;

    @Override
    public PostsResource posts() {
        return postsResource;
    }
}
