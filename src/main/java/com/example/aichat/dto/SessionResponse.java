package com.example.aichat.dto;

import com.example.aichat.domain.ChatSession;

import java.time.LocalDateTime;

public class SessionResponse {

    private Long id;
    private String title;
    private LocalDateTime updatedAt;

    public static SessionResponse from(ChatSession session) {
        SessionResponse response = new SessionResponse();
        response.setId(session.getId());
        response.setTitle(session.getTitle());
        response.setUpdatedAt(session.getUpdatedAt());
        return response;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
