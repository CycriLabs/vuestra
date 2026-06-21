package com.cycrilabs.vuestra.comments.web;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.comments.client.rest.Resources;
import com.cycrilabs.vuestra.comments.client.rest.comments.boundary.CommentsResource;

@RequiredArgsConstructor
@RequestScoped
public class ResourcesImpl implements Resources {
    private final CommentsResource commentsResource;

    @Override
    public CommentsResource comments() {
        return commentsResource;
    }
}
