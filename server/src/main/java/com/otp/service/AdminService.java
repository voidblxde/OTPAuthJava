package com.otp.service;

import com.otp.dao.OtpConfigDao;
import com.otp.dao.UserDao;
import com.otp.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;

public class AdminService {
    private static final Logger logger = LoggerFactory.getLogger(AdminService.class);

    private final OtpConfigDao otpConfigDao;
    private final UserDao userDao;

    public AdminService(OtpConfigDao otpConfigDao, UserDao userDao) {
        this.otpConfigDao = otpConfigDao;
        this.userDao = userDao;
    }

    public void updateConfig(int codeLength, int ttlSeconds) throws SQLException {
        if (codeLength < 4 || codeLength > 10) {
            throw new IllegalArgumentException("code_length must be between 4 and 10");
        }
        if (ttlSeconds <= 0) {
            throw new IllegalArgumentException("ttl_seconds must be positive");
        }
        otpConfigDao.updateConfig(codeLength, ttlSeconds);
        logger.info("Admin updated OTP config");
    }

    public List<User> listUsers() throws SQLException {
        return userDao.findAllExceptAdmin();
    }

    public boolean deleteUser(long id) throws SQLException {
        boolean deleted = userDao.deleteById(id);
        if (deleted) {
            logger.info("Admin deleted user id={}", id);
        }
        return deleted;
    }
}
