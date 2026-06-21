package com.cycrilabs.vuestra.notes.web;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.notes.client.rest.Resources;
import com.cycrilabs.vuestra.notes.client.rest.notes.boundary.NotesResource;

@RequiredArgsConstructor
@RequestScoped
public class ResourcesImpl implements Resources {
    private final NotesResource noteResource;

    @Override
    public NotesResource notes() {
        return noteResource;
    }
}
