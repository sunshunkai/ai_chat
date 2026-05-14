package com.example.aichat.dto;

public class ChatResponse {

    private boolean success;
    private String reply;
    private Long sessionId;
    private String intentCode;

    public ChatResponse() {
    }

    public ChatResponse(boolean success, String reply, Long sessionId, String intentCode) {
        this.success = success;
        this.reply = reply;
        this.sessionId = sessionId;
        this.intentCode = intentCode;
    }

    public static ChatResponse success(String reply, Long sessionId, String intentCode) {
        return new ChatResponse(true, reply, sessionId, intentCode);
    }

    public static ChatResponse failure(String reply, Long sessionId) {
        return new ChatResponse(false, reply, sessionId, null);
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getReply() {
        return reply;
    }

    public void setReply(String reply) {
        this.reply = reply;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public String getIntentCode() {
        return intentCode;
    }

    public void setIntentCode(String intentCode) {
        this.intentCode = intentCode;
    }
}
