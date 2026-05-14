package com.example.aichat.service.assistant;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface CustomerServiceAssistant {

    @SystemMessage("{{systemPrompt}}")
    String chat(@MemoryId Long memoryId,
                @UserMessage String message,
                @V("systemPrompt") String systemPrompt);
}
