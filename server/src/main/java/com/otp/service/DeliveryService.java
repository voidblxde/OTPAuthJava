package com.otp.service;

import com.otp.service.channel.EmailChannel;
import com.otp.service.channel.FileChannel;
import com.otp.service.channel.OtpChannel;
import com.otp.service.channel.SmppChannel;
import com.otp.service.channel.TelegramChannel;
import com.otp.util.ConfigLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class DeliveryService {
    private static final Logger logger = LoggerFactory.getLogger(DeliveryService.class);
    private final Map<String, OtpChannelFactory> channelFactories = new HashMap<>();
    private final Properties config;
    private final Properties smppConfig;
    private final Path projectRoot;

    @FunctionalInterface
    private interface OtpChannelFactory {
        OtpChannel create(String userLogin);
    }

    public DeliveryService(Properties config, Path projectRoot) {
        this.config = config;
        this.smppConfig = ConfigLoader.loadSmsProperties();
        this.projectRoot = projectRoot;
        registerChannels();
    }

    private void registerChannels() {
        channelFactories.put("SMS", userLogin -> new SmppChannel(smppConfig));
        channelFactories.put("EMAIL", userLogin -> new EmailChannel(config));
        channelFactories.put("TELEGRAM", userLogin -> new TelegramChannel(config.getProperty("telegram.bot.token")));
        channelFactories.put("FILE", userLogin -> new FileChannel(projectRoot.resolve("otp_codes.log"), userLogin));
    }

    public void send(String channelKey, String userLogin, String recipient, String code, int ttlSeconds) throws Exception {
        OtpChannelFactory factory = channelFactories.get(channelKey.toUpperCase());
        if (factory == null) {
            throw new IllegalArgumentException("Unknown delivery channel: " + channelKey);
        }
        OtpChannel channel = factory.create(userLogin);
        logger.info("Delivering OTP via channel={} to recipient={}", channel.channelName(), recipient);
        channel.send(recipient, code, ttlSeconds);
    }
}
