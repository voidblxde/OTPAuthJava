package com.otp.api.dto;

public class ValidateOtpResponse {
    private final boolean valid;

    public ValidateOtpResponse(boolean valid) {
        this.valid = valid;
    }

    public boolean isValid() {
        return valid;
    }
}
