package com.cycrilabs.vuestra.nexus.web.chat.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.nexus.api.chat.boundary.ChatService;
import com.cycrilabs.vuestra.nexus.client.rest.chat.boundary.ChatResource;

@RequiredArgsConstructor
@RequestScoped
public class ChatResourceImpl implements ChatResource {
    private final ChatService service;

    @Override
    public String create(final String payload) {
        return service.chat(payload);
    }
}
