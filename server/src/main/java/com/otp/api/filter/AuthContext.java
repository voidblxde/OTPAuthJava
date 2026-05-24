package com.otp.api.filter;

import com.otp.model.Role;

public class AuthContext {
    private final String login;
    private final Role role;
    private final long userId;

    public AuthContext(String login, Role role, long userId) {
        this.login = login;
        this.role = role;
        this.userId = userId;
    }

    public String getLogin() {
        return login;
    }

    public Role getRole() {
        return role;
    }

    public long getUserId() {
        return userId;
    }
}
