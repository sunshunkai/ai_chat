package com.example.aichat.service;

import com.example.aichat.domain.ChatMessage;
import com.example.aichat.mapper.ChatMessageMapper;
import com.example.aichat.service.assistant.CustomerServiceAssistant;
import com.example.aichat.service.rag.RagService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class ChatService {

    private final CustomerServiceAssistant assistant;
    private final SessionService sessionService;
    private final ChatMessageMapper chatMessageMapper;
    private final IntentRecognitionService intentRecognitionService;
    private final PromptService promptService;
    private final RagService ragService;

    public ChatService(CustomerServiceAssistant assistant,
                       SessionService sessionService,
                       ChatMessageMapper chatMessageMapper,
                       IntentRecognitionService intentRecognitionService,
                       PromptService promptService,
                       RagService ragService) {
        this.assistant = assistant;
        this.sessionService = sessionService;
        this.chatMessageMapper = chatMessageMapper;
        this.intentRecognitionService = intentRecognitionService;
        this.promptService = promptService;
        this.ragService = ragService;
    }

    public ChatResult chat(Long userId, Long sessionId, String message) {
        if (userId == null) {
            throw new IllegalArgumentException("请先登录。");
        }
        if (!StringUtils.hasText(message)) {
            throw new IllegalArgumentException("请输入你要咨询的问题。");
        }

        sessionService.requireOwnedSession(sessionId, userId);
        String cleanMessage = message.trim();
        IntentCode intentCode = intentRecognitionService.recognize(cleanMessage);

        ChatMessage userMessage = new ChatMessage();
        userMessage.setSessionId(sessionId);
        userMessage.setRole("user");
        userMessage.setContent(cleanMessage);
        userMessage.setIntentCode(intentCode.name());
        userMessage.setCreatedAt(LocalDateTime.now());
        chatMessageMapper.insert(userMessage);

        String assistantReply;
        try {
            RequestUserContext.setUserId(userId);

            // 检索RAG相关内容
            String ragContext = ragService.retrieveContext(cleanMessage, 3);
            String systemPrompt = promptService.loadCustomerServicePrompt();

            // 如果有RAG相关内容，追加到系统提示词
            if (StringUtils.hasText(ragContext)) {
                systemPrompt = systemPrompt +
                        "\n\n【RAG知识库参考内容】：\n" + ragContext +
                        "\n\n请参考以上知识库内容回答用户问题。";
            }

            String wrappedMessage = "识别意图=" + intentCode.name() + "\n用户问题=" + cleanMessage;
            assistantReply = assistant.chat(sessionId, wrappedMessage, systemPrompt);
        } catch (Exception e) {
            assistantReply = "抱歉，当前服务繁忙，请稍后重试。";
        } finally {
            RequestUserContext.clear();
        }

        ChatMessage assistantMessage = new ChatMessage();
        assistantMessage.setSessionId(sessionId);
        assistantMessage.setRole("assistant");
        assistantMessage.setContent(assistantReply);
        assistantMessage.setIntentCode(null);
        assistantMessage.setCreatedAt(LocalDateTime.now());
        chatMessageMapper.insert(assistantMessage);

        sessionService.touchSession(sessionId);
        sessionService.updateTitleIfDefault(sessionId, cleanMessage);
        return new ChatResult(assistantReply, sessionId, intentCode);
    }
}
