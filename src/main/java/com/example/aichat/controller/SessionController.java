package com.example.aichat.controller;

import com.example.aichat.domain.ChatMessage;
import com.example.aichat.domain.ChatSession;
import com.example.aichat.dto.ChatMessageResponse;
import com.example.aichat.dto.SessionResponse;
import com.example.aichat.service.SessionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@RestController
@RequestMapping("/api/sessions")
public class SessionController {

    private final SessionService sessionService;

    public SessionController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @GetMapping
    public List<SessionResponse> listSessions(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new ResponseStatusException(UNAUTHORIZED, "请先登录。");
        }
        try {
            return sessionService.listSessions(userId).stream().map(SessionResponse::from).toList();
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(BAD_REQUEST, e.getMessage(), e);
        }
    }

    @PostMapping
    public SessionResponse createSession(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new ResponseStatusException(UNAUTHORIZED, "请先登录。");
        }
        try {
            ChatSession chatSession = sessionService.createSession(userId, "新会话");
            return SessionResponse.from(chatSession);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(BAD_REQUEST, e.getMessage(), e);
        }
    }

    @GetMapping("/{sessionId}/messages")
    public List<ChatMessageResponse> listMessages(@PathVariable Long sessionId, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new ResponseStatusException(UNAUTHORIZED, "请先登录。");
        }
        try {
            List<ChatMessage> messages = sessionService.listMessages(userId, sessionId);
            return messages.stream().map(ChatMessageResponse::from).toList();
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(BAD_REQUEST, e.getMessage(), e);
        }
    }

    @PatchMapping("/{sessionId}")
    public SessionResponse renameSession(@PathVariable Long sessionId,
                                         @RequestBody RenameRequest request,
                                         HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new ResponseStatusException(UNAUTHORIZED, "请先登录。");
        }
        try {
            sessionService.renameSession(sessionId, userId, request.title());
            ChatSession updated = sessionService.requireOwnedSession(sessionId, userId);
            return SessionResponse.from(updated);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(BAD_REQUEST, e.getMessage(), e);
        }
    }

    @PostMapping("/{sessionId}/delete")
    public void deleteSession(@PathVariable Long sessionId, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new ResponseStatusException(UNAUTHORIZED, "请先登录。");
        }
        try {
            sessionService.deleteSession(sessionId, userId);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(BAD_REQUEST, e.getMessage(), e);
        }
    }

    public record RenameRequest(String title) {}
}
