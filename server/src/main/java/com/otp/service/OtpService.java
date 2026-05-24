package com.otp.service;

import com.otp.dao.OtpCodeDao;
import com.otp.dao.OtpConfigDao;
import com.otp.model.OtpCode;
import com.otp.model.OtpConfig;
import com.otp.model.OtpStatus;
import com.otp.util.CodeGenerator;
import com.otp.util.PasswordHasher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class OtpService {
    private static final Logger logger = LoggerFactory.getLogger(OtpService.class);

    private final OtpConfigDao otpConfigDao;
    private final OtpCodeDao otpCodeDao;
    private final DeliveryService deliveryService;

    public OtpService(OtpConfigDao otpConfigDao, OtpCodeDao otpCodeDao, DeliveryService deliveryService) {
        this.otpConfigDao = otpConfigDao;
        this.otpCodeDao = otpCodeDao;
        this.deliveryService = deliveryService;
    }

    public void generateAndSend(long userId, String userLogin, String channel, String recipient, String operationId)
            throws Exception {
        OtpConfig config = otpConfigDao.getConfig();
        String code = CodeGenerator.generate(config.getCodeLength());
        String codeHash = PasswordHasher.hash(code);

        OtpCode otpCode = new OtpCode();
        otpCode.setUserId(userId);
        otpCode.setOperationId(operationId);
        otpCode.setCodeHash(codeHash);
        otpCode.setStatus(OtpStatus.ACTIVE);
        otpCode.setChannel(channel.toUpperCase());
        otpCode.setRecipient(recipient);
        otpCode.setExpiresAt(LocalDateTime.now().plusSeconds(config.getTtlSeconds()));

        otpCodeDao.insert(otpCode);
        deliveryService.send(channel, userLogin, recipient, code, config.getTtlSeconds());
        logger.info("OTP generated for userId={}, channel={}", userId, channel);
    }

    public boolean validate(long userId, String code, String operationId) throws SQLException {
        List<OtpCode> activeCodes = otpCodeDao.findActiveByUserAndOperation(userId, operationId);
        for (OtpCode otpCode : activeCodes) {
            if (otpCodeDao.isExpired(otpCode)) {
                continue;
            }
            if (PasswordHasher.verify(code, otpCode.getCodeHash())) {
                otpCodeDao.markUsed(otpCode.getId());
                logger.info("OTP validated successfully for userId={}", userId);
                return true;
            }
        }
        logger.warn("OTP validation failed for userId={}", userId);
        return false;
    }
}
