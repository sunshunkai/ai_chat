package com.example.aichat.service;

public class ChatResult {

    private final String reply;
    private final Long sessionId;
    private final IntentCode intentCode;

    public ChatResult(String reply, Long sessionId, IntentCode intentCode) {
        this.reply = reply;
        this.sessionId = sessionId;
        this.intentCode = intentCode;
    }

    public String getReply() {
        return reply;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public IntentCode getIntentCode() {
        return intentCode;
    }
}
