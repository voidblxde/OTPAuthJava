package com.otp.api.dto;

public class UpdatedResponse {
    private final boolean updated;

    public UpdatedResponse(boolean updated) {
        this.updated = updated;
    }

    public boolean isUpdated() {
        return updated;
    }
}
