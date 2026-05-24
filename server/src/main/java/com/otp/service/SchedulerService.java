package com.otp.service;

import com.otp.dao.OtpCodeDao;
import com.otp.dao.OtpConfigDao;
import com.otp.dao.UserDao;
import com.otp.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class SchedulerService {
    private static final Logger logger = LoggerFactory.getLogger(SchedulerService.class);

    private final OtpCodeDao otpCodeDao;
    private final long intervalSeconds;
    private ScheduledExecutorService executor;

    public SchedulerService(OtpCodeDao otpCodeDao, long intervalSeconds) {
        this.otpCodeDao = otpCodeDao;
        this.intervalSeconds = intervalSeconds;
    }

    public void start() {
        executor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "otp-cleanup");
            t.setDaemon(true);
            return t;
        });
        executor.scheduleAtFixedRate(this::cleanupExpiredCodes, intervalSeconds, intervalSeconds, TimeUnit.SECONDS);
        logger.info("OTP cleanup scheduler started, interval={}s", intervalSeconds);
    }

    private void cleanupExpiredCodes() {
        try {
            otpCodeDao.expireOverdue();
        } catch (SQLException e) {
            logger.error("Failed to expire overdue OTP codes", e);
        }
    }

    public void stop() {
        if (executor != null) {
            executor.shutdown();
            logger.info("OTP cleanup scheduler stopped");
        }
    }
}
