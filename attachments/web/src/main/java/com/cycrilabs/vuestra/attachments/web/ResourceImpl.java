package com.cycrilabs.vuestra.attachments.web;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.client.rest.Resources;
import com.cycrilabs.vuestra.attachments.client.rest.attachments.boundary.AttachmentsResource;

@RequiredArgsConstructor
@RequestScoped
public class ResourceImpl implements Resources {
    private final AttachmentsResource attachments;

    @Override
    public AttachmentsResource attachments() {
        return attachments;
    }
}
