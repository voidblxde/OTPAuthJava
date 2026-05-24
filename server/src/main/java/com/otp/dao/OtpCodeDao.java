package com.otp.dao;

import com.otp.model.OtpCode;
import com.otp.model.OtpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OtpCodeDao {
    private static final Logger logger = LoggerFactory.getLogger(OtpCodeDao.class);

    public long insert(OtpCode otpCode) throws SQLException {
        String sql = """
                INSERT INTO otp_codes (user_id, operation_id, code_hash, status, channel, recipient, expires_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, otpCode.getUserId());
            ps.setString(2, otpCode.getOperationId());
            ps.setString(3, otpCode.getCodeHash());
            ps.setString(4, otpCode.getStatus().name());
            ps.setString(5, otpCode.getChannel());
            ps.setString(6, otpCode.getRecipient());
            ps.setTimestamp(7, Timestamp.valueOf(otpCode.getExpiresAt()));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Failed to insert OTP code");
                }
                long id = rs.getLong("id");
                logger.info("OTP code stored: userId={}, channel={}, id={}", otpCode.getUserId(), otpCode.getChannel(), id);
                return id;
            }
        }
    }

    public List<OtpCode> findActiveByUserAndOperation(long userId, String operationId) throws SQLException {
        String sql = """
                SELECT id, user_id, operation_id, code_hash, status, channel, recipient,
                       created_at, expires_at, used_at
                FROM otp_codes
                WHERE user_id = ? AND status = 'ACTIVE'
                  AND (operation_id = ? OR (? IS NULL AND operation_id IS NULL))
                ORDER BY created_at DESC
                """;
        List<OtpCode> codes = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setString(2, operationId);
            ps.setString(3, operationId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    codes.add(mapRow(rs));
                }
            }
        }
        return codes;
    }

    public Optional<OtpCode> findActiveById(long id) throws SQLException {
        String sql = """
                SELECT id, user_id, operation_id, code_hash, status, channel, recipient,
                       created_at, expires_at, used_at
                FROM otp_codes WHERE id = ? AND status = 'ACTIVE'
                """;
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        }
    }

    public void markUsed(long id) throws SQLException {
        String sql = "UPDATE otp_codes SET status = 'USED', used_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
            logger.info("OTP code marked as USED: id={}", id);
        }
    }

    public int expireOverdue() throws SQLException {
        String sql = """
                UPDATE otp_codes SET status = 'EXPIRED'
                WHERE status = 'ACTIVE' AND expires_at < CURRENT_TIMESTAMP
                """;
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int count = ps.executeUpdate();
            if (count > 0) {
                logger.info("Expired {} overdue OTP codes", count);
            }
            return count;
        }
    }

    private OtpCode mapRow(ResultSet rs) throws SQLException {
        OtpCode code = new OtpCode();
        code.setId(rs.getLong("id"));
        code.setUserId(rs.getLong("user_id"));
        code.setOperationId(rs.getString("operation_id"));
        code.setCodeHash(rs.getString("code_hash"));
        code.setStatus(OtpStatus.fromString(rs.getString("status")));
        code.setChannel(rs.getString("channel"));
        code.setRecipient(rs.getString("recipient"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            code.setCreatedAt(createdAt.toLocalDateTime());
        }
        Timestamp expiresAt = rs.getTimestamp("expires_at");
        if (expiresAt != null) {
            code.setExpiresAt(expiresAt.toLocalDateTime());
        }
        Timestamp usedAt = rs.getTimestamp("used_at");
        if (usedAt != null) {
            code.setUsedAt(usedAt.toLocalDateTime());
        }
        return code;
    }

    public boolean isExpired(OtpCode code) {
        return code.getExpiresAt() != null && code.getExpiresAt().isBefore(LocalDateTime.now());
    }
}
