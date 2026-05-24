package com.otp.service.channel;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FileChannel implements OtpChannel {
    private static final Logger logger = LoggerFactory.getLogger(FileChannel.class);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final Path logFile;
    private final String userLogin;

    public FileChannel(Path logFile, String userLogin) {
        this.logFile = logFile;
        this.userLogin = userLogin;
    }

    @Override
    public void send(String recipient, String code, int ttlSeconds) throws IOException {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String line = String.format("[%s] user=%s recipient=%s code=%s ttl=%ds%n",
                timestamp, userLogin, recipient, code, ttlSeconds);
        try (PrintWriter writer = new PrintWriter(new FileWriter(logFile.toFile(), true))) {
            writer.print(line);
        }
        logger.info("OTP written to file channel for user={}", userLogin);
    }

    @Override
    public String channelName() {
        return "FILE";
    }
}
