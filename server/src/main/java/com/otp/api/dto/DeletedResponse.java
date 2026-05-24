package com.otp.api.dto;

public class DeletedResponse {
    private final boolean deleted;

    public DeletedResponse(boolean deleted) {
        this.deleted = deleted;
    }

    public boolean isDeleted() {
        return deleted;
    }
}
