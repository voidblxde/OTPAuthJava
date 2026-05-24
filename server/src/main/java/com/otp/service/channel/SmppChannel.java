package com.otp.service.channel;

import org.jsmpp.bean.Alphabet;
import org.jsmpp.bean.BindType;
import org.jsmpp.bean.ESMClass;
import org.jsmpp.bean.GeneralDataCoding;
import org.jsmpp.bean.NumberingPlanIndicator;
import org.jsmpp.bean.RegisteredDelivery;
import org.jsmpp.bean.SMSCDeliveryReceipt;
import org.jsmpp.bean.TypeOfNumber;
import org.jsmpp.session.BindParameter;
import org.jsmpp.session.SMPPSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public class SmppChannel implements OtpChannel {
    private static final Logger logger = LoggerFactory.getLogger(SmppChannel.class);

    private final String host;
    private final int port;
    private final String systemId;
    private final String password;
    private final String systemType;
    private final String sourceAddress;

    public SmppChannel(Properties smppConfig) {
        this.host = smppConfig.getProperty("smpp.host", "localhost");
        this.port = Integer.parseInt(smppConfig.getProperty("smpp.port", "2775"));
        this.systemId = smppConfig.getProperty("smpp.system_id");
        this.password = smppConfig.getProperty("smpp.password");
        this.systemType = smppConfig.getProperty("smpp.system_type", "OTP");
        this.sourceAddress = smppConfig.getProperty("smpp.source_addr", "OTPService");
    }

    @Override
    public void send(String recipient, String code, int ttlSeconds) throws IOException {
        SMPPSession session = new SMPPSession();
        String message = String.format("Your OTP code: %s (valid for %d seconds)", code, ttlSeconds);

        try {
            BindParameter bindParameter = new BindParameter(
                    BindType.BIND_TX,
                    systemId,
                    password,
                    systemType,
                    TypeOfNumber.UNKNOWN,
                    NumberingPlanIndicator.UNKNOWN,
                    sourceAddress
            );

            session.connectAndBind(host, port, bindParameter);

            session.submitShortMessage(
                    systemType,
                    TypeOfNumber.UNKNOWN,
                    NumberingPlanIndicator.UNKNOWN,
                    sourceAddress,
                    TypeOfNumber.UNKNOWN,
                    NumberingPlanIndicator.UNKNOWN,
                    recipient,
                    new ESMClass(),
                    (byte) 0,
                    (byte) 1,
                    null,
                    null,
                    new RegisteredDelivery(SMSCDeliveryReceipt.DEFAULT),
                    (byte) 0,
                    new GeneralDataCoding(Alphabet.ALPHA_DEFAULT),
                    (byte) 0,
                    message.getBytes(StandardCharsets.UTF_8)
            );

            logger.info("OTP sent via SMPP to {} through {}:{}", recipient, host, port);
        } catch (Exception e) {
            logger.error("SMPP delivery failed for recipient={}: {}", recipient, e.getMessage());
            throw new IOException("SMPP delivery failed: " + e.getMessage(), e);
        } finally {
            session.unbindAndClose();
        }
    }

    @Override
    public String channelName() {
        return "SMS";
    }
}
