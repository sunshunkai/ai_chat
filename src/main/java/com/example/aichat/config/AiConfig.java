package com.example.aichat.config;

import com.example.aichat.service.assistant.CustomerServiceAssistant;
import com.example.aichat.service.assistant.IntentClassifier;
import com.example.aichat.service.PromptService;
import com.example.aichat.service.rag.RagService;
import com.example.aichat.service.tool.CustomerServiceTools;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.service.AiServices;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class AiConfig {

    @Bean
    public OpenAiChatModel openAiChatModel(
            @Value("${app.ai.base-url}") String baseUrl,
            @Value("${app.ai.api-key}") String apiKey,
            @Value("${app.ai.model-name}") String modelName,
            @Value("${app.ai.timeout-seconds:60}") long timeoutSeconds
    ) {
        return OpenAiChatModel.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .modelName(modelName)
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .logRequests(false)
                .logResponses(false)
                .build();
    }

    @Bean
    public EmbeddingModel embeddingModel(
            @Value("${app.ai.base-url}") String baseUrl,
            @Value("${app.ai.api-key}") String apiKey
    ) {
        return OpenAiEmbeddingModel.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .modelName("text-embedding-v4")
                .timeout(Duration.ofSeconds(30))
                .build();
    }

    @Bean
    public CustomerServiceAssistant customerServiceAssistant(OpenAiChatModel chatModel,
                                                             CustomerServiceTools customerServiceTools) {
        return AiServices.builder(CustomerServiceAssistant.class)
                .chatLanguageModel(chatModel)
                .tools(customerServiceTools)
                .chatMemoryProvider(memoryId -> MessageWindowChatMemory.withMaxMessages(20))
                .build();
    }

    @Bean
    public IntentClassifier intentClassifier(OpenAiChatModel chatModel,
                                              PromptService promptService) {
        return AiServices.builder(IntentClassifier.class)
                .chatLanguageModel(chatModel)
                .chatMemoryProvider(memoryId -> MessageWindowChatMemory.withMaxMessages(5))
                .build();
    }
}
