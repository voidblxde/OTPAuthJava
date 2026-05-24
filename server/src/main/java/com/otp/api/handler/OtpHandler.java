package com.otp.api.handler;

import com.otp.api.HttpUtil;
import com.otp.api.dto.GenerateOtpRequest;
import com.otp.api.dto.MessageResponse;
import com.otp.api.dto.ValidateOtpRequest;
import com.otp.api.dto.ValidateOtpResponse;
import com.otp.api.filter.AuthContext;
import com.otp.api.filter.AuthenticatedHandler;
import com.otp.service.OtpService;
import com.otp.util.JsonUtil;
import com.sun.net.httpserver.HttpExchange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class OtpHandler implements AuthenticatedHandler {
    private static final Logger logger = LoggerFactory.getLogger(OtpHandler.class);

    private final OtpService otpService;

    public OtpHandler(OtpService otpService) {
        this.otpService = otpService;
    }

    @Override
    public void handle(HttpExchange exchange, AuthContext auth) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        try {
            if ("POST".equals(method) && "/api/otp/generate".equals(path)) {
                handleGenerate(exchange, auth);
            } else if ("POST".equals(method) && "/api/otp/validate".equals(path)) {
                handleValidate(exchange, auth);
            } else {
                HttpUtil.sendMethodNotAllowed(exchange);
            }
        } catch (IllegalArgumentException e) {
            logger.warn("OTP request rejected: {}", e.getMessage());
            HttpUtil.sendError(exchange, 400, e.getMessage());
        } catch (Exception e) {
            logger.error("OTP handler error", e);
            HttpUtil.sendError(exchange, 500, "Internal server error");
        }
    }

    private void handleGenerate(HttpExchange exchange, AuthContext auth) throws Exception {
        GenerateOtpRequest request = JsonUtil.fromJson(HttpUtil.readBody(exchange), GenerateOtpRequest.class);
        if (request.getChannel() == null || request.getRecipient() == null) {
            throw new IllegalArgumentException("channel and recipient are required");
        }
        otpService.generateAndSend(
                auth.getUserId(),
                auth.getLogin(),
                request.getChannel(),
                request.getRecipient(),
                request.getOperationId());
        HttpUtil.sendJson(exchange, 200, new MessageResponse("Code sent"));
    }

    private void handleValidate(HttpExchange exchange, AuthContext auth) throws Exception {
        ValidateOtpRequest request = JsonUtil.fromJson(HttpUtil.readBody(exchange), ValidateOtpRequest.class);
        if (request.getCode() == null || request.getCode().isBlank()) {
            throw new IllegalArgumentException("code is required");
        }
        boolean valid = otpService.validate(auth.getUserId(), request.getCode(), request.getOperationId());
        HttpUtil.sendJson(exchange, 200, new ValidateOtpResponse(valid));
    }
}
