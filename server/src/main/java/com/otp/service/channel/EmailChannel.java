package com.otp.service.channel;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Properties;

public class EmailChannel implements OtpChannel {
    private static final Logger logger = LoggerFactory.getLogger(EmailChannel.class);
    private final Session session;
    private final String fromAddress;

    public EmailChannel(Properties config) {
        this.fromAddress = config.getProperty("smtp.from");
        Properties mailProps = new Properties();
        mailProps.put("mail.smtp.host", config.getProperty("smtp.host"));
        mailProps.put("mail.smtp.port", config.getProperty("smtp.port", "587"));
        mailProps.put("mail.smtp.auth", "true");
        mailProps.put("mail.smtp.starttls.enable", "true");

        String username = config.getProperty("smtp.username");
        String password = config.getProperty("smtp.password");
        this.session = Session.getInstance(mailProps, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });
    }

    @Override
    public void send(String recipient, String code, int ttlSeconds) throws MessagingException {
        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(fromAddress));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipient));
        message.setSubject("Ваш OTP-код");
        message.setText(String.format(
                "Ваш одноразовый код: %s%nСрок действия: %d секунд.", code, ttlSeconds));

        Transport.send(message);
        logger.info("OTP sent via email to {}", recipient);
    }

    @Override
    public String channelName() {
        return "EMAIL";
    }
}
