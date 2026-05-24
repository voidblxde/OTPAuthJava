package com.otp.api.handler;

import com.otp.api.HttpUtil;
import com.otp.api.dto.LoginRequest;
import com.otp.api.dto.LoginResponse;
import com.otp.api.dto.RegisterRequest;
import com.otp.api.dto.TokenResponse;
import com.otp.model.Role;
import com.otp.service.AuthService;
import com.otp.util.JsonUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class AuthHandler implements HttpHandler {
    private static final Logger logger = LoggerFactory.getLogger(AuthHandler.class);

    private final AuthService authService;

    public AuthHandler(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        try {
            if ("POST".equals(method) && "/api/auth/register".equals(path)) {
                handleRegister(exchange);
            } else if ("POST".equals(method) && "/api/auth/login".equals(path)) {
                handleLogin(exchange);
            } else {
                HttpUtil.sendMethodNotAllowed(exchange);
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            logger.warn("Auth request rejected: {}", e.getMessage());
            HttpUtil.sendError(exchange, 400, e.getMessage());
        } catch (Exception e) {
            logger.error("Auth handler error", e);
            HttpUtil.sendError(exchange, 500, "Internal server error");
        }
    }

    private void handleRegister(HttpExchange exchange) throws Exception {
        RegisterRequest request = JsonUtil.fromJson(HttpUtil.readBody(exchange), RegisterRequest.class);
        Role role = request.getRole() != null ? Role.fromString(request.getRole()) : Role.USER;
        String token = authService.register(request.getLogin(), request.getPassword(), role);
        HttpUtil.sendJson(exchange, 200, new TokenResponse(token));
    }

    private void handleLogin(HttpExchange exchange) throws Exception {
        LoginRequest request = JsonUtil.fromJson(HttpUtil.readBody(exchange), LoginRequest.class);
        AuthService.LoginResult result = authService.login(request.getLogin(), request.getPassword());
        HttpUtil.sendJson(exchange, 200, new LoginResponse(result.token(), result.expiresIn()));
    }
}
