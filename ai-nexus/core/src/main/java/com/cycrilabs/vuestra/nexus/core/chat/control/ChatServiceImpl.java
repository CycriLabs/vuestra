package com.cycrilabs.vuestra.nexus.core.chat.control;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.nexus.api.chat.boundary.ChatService;

@RequiredArgsConstructor
@RequestScoped
public class ChatServiceImpl implements ChatService {
    @Override
    public String chat(final String payload) {
        return "";
    }
}
