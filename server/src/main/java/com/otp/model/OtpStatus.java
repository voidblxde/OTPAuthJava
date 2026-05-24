package com.otp.model;

public enum OtpStatus {
    ACTIVE,
    EXPIRED,
    USED;

    public static OtpStatus fromString(String value) {
        return OtpStatus.valueOf(value.toUpperCase());
    }
}
