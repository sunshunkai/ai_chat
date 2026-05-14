package com.example.aichat.service;

import com.example.aichat.domain.User;
import com.example.aichat.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.regex.Pattern;

@Service
public class AuthService {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^1\\d{10}$");

    private final UserMapper userMapper;

    public AuthService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public User register(String phone, String password, String displayName) {
        String normalizedPhone = normalizePhone(phone);
        if (!StringUtils.hasText(password) || password.length() < 6) {
            throw new IllegalArgumentException("密码至少需要 6 位字符。");
        }
        if (!StringUtils.hasText(displayName)) {
            throw new IllegalArgumentException("请输入昵称。");
        }

        User existingUser = userMapper.findByPhone(normalizedPhone);
        if (existingUser != null) {
            throw new IllegalArgumentException("手机号已注册，请直接登录。");
        }

        User user = new User();
        user.setPhone(normalizedPhone);
        user.setDisplayName(displayName.trim());
        user.setPasswordHash(hashPassword(password));
        userMapper.insert(user);
        return user;
    }

    public User login(String phone, String password) {
        String normalizedPhone = normalizePhone(phone);
        if (!StringUtils.hasText(password)) {
            throw new IllegalArgumentException("请输入密码。");
        }

        User user = userMapper.findByPhone(normalizedPhone);
        if (user == null) {
            throw new IllegalArgumentException("手机号未注册，请先注册。");
        }
        if (!hashPassword(password).equals(user.getPasswordHash())) {
            throw new IllegalArgumentException("密码错误。");
        }
        return user;
    }

    private String normalizePhone(String phone) {
        if (!StringUtils.hasText(phone)) {
            throw new IllegalArgumentException("请输入手机号。");
        }
        String normalized = phone.trim();
        if (!PHONE_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException("手机号格式不正确。");
        }
        return normalized;
    }

    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }
}
