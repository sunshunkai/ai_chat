package com.example.aichat.dto;

import com.example.aichat.domain.ChatMessage;

import java.time.LocalDateTime;

public class ChatMessageResponse {

    private String role;
    private String content;
    private String intentCode;
    private LocalDateTime createdAt;

    public static ChatMessageResponse from(ChatMessage message) {
        ChatMessageResponse response = new ChatMessageResponse();
        response.setRole(message.getRole());
        response.setContent(message.getContent());
        response.setIntentCode(message.getIntentCode());
        response.setCreatedAt(message.getCreatedAt());
        return response;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getIntentCode() {
        return intentCode;
    }

    public void setIntentCode(String intentCode) {
        this.intentCode = intentCode;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
