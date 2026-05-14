package com.example.aichat.dto;

import com.example.aichat.domain.User;

public class UserProfile {

    private Long id;
    private String phone;
    private String displayName;

    public static UserProfile from(User user) {
        UserProfile profile = new UserProfile();
        profile.setId(user.getId());
        profile.setPhone(user.getPhone());
        profile.setDisplayName(user.getDisplayName());
        return profile;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }
}
