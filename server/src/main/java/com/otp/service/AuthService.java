package com.otp.service;

import com.otp.dao.UserDao;
import com.otp.model.Role;
import com.otp.model.User;
import com.otp.util.JwtUtil;
import com.otp.util.PasswordHasher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;

public class AuthService {
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final UserDao userDao;
    private final JwtUtil jwtUtil;

    public AuthService(UserDao userDao, JwtUtil jwtUtil) {
        this.userDao = userDao;
        this.jwtUtil = jwtUtil;
    }

    public String register(String login, String password, Role role) throws SQLException {
        if (login == null || login.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Login and password are required");
        }
        if (role == Role.ADMIN && userDao.adminExists()) {
            throw new IllegalStateException("Admin already exists");
        }
        if (userDao.findByLogin(login).isPresent()) {
            throw new IllegalStateException("User already exists");
        }

        String hash = PasswordHasher.hash(password);
        User user = userDao.create(login, hash, role);
        logger.info("User registered: login={}, role={}", login, role);
        return jwtUtil.generateToken(user.getLogin(), user.getRole());
    }

    public LoginResult login(String login, String password) throws SQLException {
        if (login == null || login.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Login and password are required");
        }
        User user = userDao.findByLogin(login)
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        if (!PasswordHasher.verify(password, user.getPasswordHash())) {
            logger.warn("Failed login attempt for login={}", login);
            throw new IllegalArgumentException("Invalid credentials");
        }

        logger.info("User logged in: login={}", login);
        return new LoginResult(jwtUtil.generateToken(user.getLogin(), user.getRole()), jwtUtil.getExpirationSeconds());
    }

    public record LoginResult(String token, long expiresIn) {
    }
}
