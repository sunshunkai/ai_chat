package com.example.aichat.service;

import com.example.aichat.domain.ChatMessage;
import com.example.aichat.domain.ChatSession;
import com.example.aichat.mapper.ChatMessageMapper;
import com.example.aichat.mapper.ChatSessionMapper;
import com.example.aichat.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SessionService {

    private final UserMapper userMapper;
    private final ChatSessionMapper chatSessionMapper;
    private final ChatMessageMapper chatMessageMapper;

    public SessionService(UserMapper userMapper, ChatSessionMapper chatSessionMapper, ChatMessageMapper chatMessageMapper) {
        this.userMapper = userMapper;
        this.chatSessionMapper = chatSessionMapper;
        this.chatMessageMapper = chatMessageMapper;
    }

    public ChatSession createSession(Long userId, String title) {
        requireValidUser(userId);
        ChatSession session = new ChatSession();
        session.setUserId(userId);
        session.setTitle(title == null || title.isBlank() ? "新会话" : title.trim());
        LocalDateTime now = LocalDateTime.now();
        session.setCreatedAt(now);
        session.setUpdatedAt(now);
        chatSessionMapper.insert(session);
        return session;
    }

    public List<ChatSession> listSessions(Long userId) {
        requireValidUser(userId);
        return chatSessionMapper.findByUserId(userId);
    }

    public ChatSession requireOwnedSession(Long sessionId, Long userId) {
        requireValidUser(userId);
        if (sessionId == null) {
            throw new IllegalArgumentException("请先选择会话。");
        }
        ChatSession session = chatSessionMapper.findById(sessionId);
        if (session == null) {
            throw new IllegalArgumentException("会话不存在。");
        }
        if (!userId.equals(session.getUserId())) {
            throw new IllegalArgumentException("无权访问该会话。");
        }
        return session;
    }

    public List<ChatMessage> listMessages(Long userId, Long sessionId) {
        requireOwnedSession(sessionId, userId);
        return chatMessageMapper.findBySessionId(sessionId);
    }

    public void touchSession(Long sessionId) {
        chatSessionMapper.touchUpdatedAt(sessionId);
    }

    public void updateTitleIfDefault(Long sessionId, String newTitle) {
        ChatSession session = chatSessionMapper.findById(sessionId);
        if (session != null && "新会话".equals(session.getTitle())) {
            chatSessionMapper.updateTitle(sessionId, newTitle.trim().substring(0, Math.min(30, newTitle.trim().length())));
        }
    }

    public void renameSession(Long sessionId, Long userId, String newTitle) {
        requireOwnedSession(sessionId, userId);
        if (!StringUtils.hasText(newTitle)) {
            throw new IllegalArgumentException("会话名称不能为空。");
        }
        String trimmedTitle = newTitle.trim();
        if (trimmedTitle.length() > 50) {
            trimmedTitle = trimmedTitle.substring(0, 50);
        }
        chatSessionMapper.updateTitle(sessionId, trimmedTitle);
    }

    public void deleteSession(Long sessionId, Long userId) {
        ChatSession session = requireOwnedSession(sessionId, userId);
        // 先删除该会话的所有消息
        chatMessageMapper.deleteBySessionId(sessionId);
        // 再删除会话
        chatSessionMapper.deleteById(sessionId);
    }

    private void requireValidUser(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("请先登录。");
        }
        if (userMapper.findById(userId) == null) {
            throw new IllegalArgumentException("用户不存在，请重新登录。");
        }
    }
}
