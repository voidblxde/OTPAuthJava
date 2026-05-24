package com.otp.service.channel;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class TelegramChannel implements OtpChannel {
    private static final Logger logger = LoggerFactory.getLogger(TelegramChannel.class);
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient client;
    private final String botToken;

    public TelegramChannel(String botToken) {
        this.botToken = botToken;
        this.client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build();
    }

    @Override
    public void send(String recipient, String code, int ttlSeconds) throws IOException {
        String url = "https://api.telegram.org/bot" + botToken + "/sendMessage";
        String bodyJson = String.format(
                "{\"chat_id\":\"%s\",\"text\":\"Your OTP code: %s (valid for %d seconds)\"}",
                recipient, code, ttlSeconds);

        Request request = new Request.Builder()
                .url(url)
                .post(RequestBody.create(bodyJson, JSON))
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Telegram API error: HTTP " + response.code());
            }
            String responseBody = response.body() != null ? response.body().string() : "";
            JsonObject json = JsonParser.parseString(responseBody).getAsJsonObject();
            if (!json.get("ok").getAsBoolean()) {
                throw new IOException("Telegram API returned ok=false");
            }
        }
        logger.info("OTP sent via Telegram to chat_id={}", recipient);
    }

    @Override
    public String channelName() {
        return "TELEGRAM";
    }
}
