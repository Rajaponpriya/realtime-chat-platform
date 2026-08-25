package com.realtimechat.chat.dto;

public class MemberResponse {

    private Long userId;
    private String username;
    private String displayName;

    public MemberResponse() {
    }

    public MemberResponse(Long userId, String username, String displayName) {
        this.userId = userId;
        this.username = username;
        this.displayName = displayName;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getDisplayName() {
        return displayName;
    }
}
