package com.otp.api.dto;

public class UserSummary {
    private final long id;
    private final String login;

    public UserSummary(long id, String login) {
        this.id = id;
        this.login = login;
    }

    public long getId() {
        return id;
    }

    public String getLogin() {
        return login;
    }
}
