package com.otp.service.channel;

public interface OtpChannel {
    void send(String recipient, String code, int ttlSeconds) throws Exception;

    String channelName();
}
