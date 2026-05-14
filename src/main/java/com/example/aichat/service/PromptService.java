package com.example.aichat.service;

import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Service
public class PromptService {

    private final ResourceLoader resourceLoader;

    public PromptService(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    public String loadCustomerServicePrompt() {
        return load("classpath:prompts/customer-service-system-prompt.txt");
    }

    public String loadIntentClassifierPrompt() {
        return load("classpath:prompts/intent-classifier-system-prompt.txt");
    }

    private String load(String location) {
        Resource resource = resourceLoader.getResource(location);
        try {
            return StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("无法加载提示词文件: " + location, e);
        }
    }
}
