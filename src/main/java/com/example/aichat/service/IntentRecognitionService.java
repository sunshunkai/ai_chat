package com.example.aichat.service;

import com.example.aichat.service.assistant.IntentClassifier;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class IntentRecognitionService {

    private final IntentClassifier intentClassifier;
    private final PromptService promptService;

    public IntentRecognitionService(IntentClassifier intentClassifier, PromptService promptService) {
        this.intentClassifier = intentClassifier;
        this.promptService = promptService;
    }

    public IntentCode recognize(String rawMessage) {
        if (!StringUtils.hasText(rawMessage)) {
            return IntentCode.GENERAL;
        }

        try {
            String classifierPrompt = promptService.loadIntentClassifierPrompt();
            String result = intentClassifier.classify(0L, rawMessage.trim(), classifierPrompt);
            return parseIntentCode(result.trim());
        } catch (Exception e) {
            return IntentCode.GENERAL;
        }
    }

    private IntentCode parseIntentCode(String raw) {
        for (IntentCode code : IntentCode.values()) {
            if (raw.contains(code.name())) {
                return code;
            }
        }
        return IntentCode.GENERAL;
    }
}
