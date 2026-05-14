package com.example.aichat.controller;

import com.example.aichat.domain.User;
import com.example.aichat.dto.AuthResponse;
import com.example.aichat.dto.LoginRequest;
import com.example.aichat.dto.RegisterRequest;
import com.example.aichat.dto.UserProfile;
import com.example.aichat.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public AuthResponse register(@RequestBody RegisterRequest request, HttpSession session) {
        try {
            User user = authService.register(request.getPhone(), request.getPassword(), request.getDisplayName());
            session.setAttribute("userId", user.getId());
            session.setAttribute("phone", user.getPhone());
            session.setAttribute("displayName", user.getDisplayName());
            return AuthResponse.success("注册成功。", UserProfile.from(user));
        } catch (IllegalArgumentException e) {
            return AuthResponse.failure(e.getMessage());
        }
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request, HttpSession session) {
        try {
            User user = authService.login(request.getPhone(), request.getPassword());
            session.setAttribute("userId", user.getId());
            session.setAttribute("phone", user.getPhone());
            session.setAttribute("displayName", user.getDisplayName());
            return AuthResponse.success("登录成功。", UserProfile.from(user));
        } catch (IllegalArgumentException e) {
            return AuthResponse.failure(e.getMessage());
        }
    }

    @PostMapping("/logout")
    public AuthResponse logout(HttpSession session) {
        session.invalidate();
        return AuthResponse.success("已退出登录。", null);
    }
}
