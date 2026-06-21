package com.cycrilabs.vuestra.nexus.core.chat.boundary;

import dev.langchain4j.service.Result;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;

@RegisterAiService
public interface ChatAi {
    @SystemMessage(value = "Keep your answer very short and simple.")
    Result<String> chat(@UserMessage String payload);
}
