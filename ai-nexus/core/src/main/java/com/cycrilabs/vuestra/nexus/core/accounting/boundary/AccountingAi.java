package com.cycrilabs.vuestra.nexus.core.accounting.boundary;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;

@RegisterAiService(tools = AccountingTools.class)
public interface AccountingAi {
    @UserMessage(value = """
            {user}
            """)
    @SystemMessage(value = """
            {system}
            """)
    String chat(final String user, final String system);
}
