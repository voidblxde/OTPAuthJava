package com.otp.dao;

import com.otp.model.OtpConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class OtpConfigDao {
    private static final Logger logger = LoggerFactory.getLogger(OtpConfigDao.class);

    public OtpConfig getConfig() throws SQLException {
        String sql = "SELECT id, code_length, ttl_seconds FROM otp_config WHERE id = 1";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) {
                throw new SQLException("OTP config row not found");
            }
            return new OtpConfig(rs.getInt("id"), rs.getInt("code_length"), rs.getInt("ttl_seconds"));
        }
    }

    public void updateConfig(int codeLength, int ttlSeconds) throws SQLException {
        String sql = "UPDATE otp_config SET code_length = ?, ttl_seconds = ? WHERE id = 1";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, codeLength);
            ps.setInt(2, ttlSeconds);
            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new SQLException("Failed to update OTP config");
            }
            logger.info("OTP config updated: codeLength={}, ttlSeconds={}", codeLength, ttlSeconds);
        }
    }
}
