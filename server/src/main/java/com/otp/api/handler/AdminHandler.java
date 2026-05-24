package com.otp.api.handler;

import com.otp.api.HttpUtil;
import com.otp.api.dto.DeletedResponse;
import com.otp.api.dto.UpdateConfigRequest;
import com.otp.api.dto.UpdatedResponse;
import com.otp.api.dto.UserSummary;
import com.otp.api.filter.AuthContext;
import com.otp.api.filter.AuthenticatedHandler;
import com.otp.service.AdminService;
import com.otp.util.JsonUtil;
import com.sun.net.httpserver.HttpExchange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;

public class AdminHandler implements AuthenticatedHandler {
    private static final Logger logger = LoggerFactory.getLogger(AdminHandler.class);

    private final AdminService adminService;

    public AdminHandler(AdminService adminService) {
        this.adminService = adminService;
    }

    @Override
    public void handle(HttpExchange exchange, AuthContext auth) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        try {
            if ("PUT".equals(method) && "/api/admin/config".equals(path)) {
                handleUpdateConfig(exchange);
            } else if ("GET".equals(method) && "/api/admin/users".equals(path)) {
                handleListUsers(exchange);
            } else if ("DELETE".equals(method) && path.startsWith("/api/admin/users/")) {
                handleDeleteUser(exchange, path);
            } else {
                HttpUtil.sendMethodNotAllowed(exchange);
            }
        } catch (IllegalArgumentException e) {
            logger.warn("Admin request rejected: {}", e.getMessage());
            HttpUtil.sendError(exchange, 400, e.getMessage());
        } catch (Exception e) {
            logger.error("Admin handler error", e);
            HttpUtil.sendError(exchange, 500, "Internal server error");
        }
    }

    private void handleUpdateConfig(HttpExchange exchange) throws Exception {
        UpdateConfigRequest request = JsonUtil.fromJson(HttpUtil.readBody(exchange), UpdateConfigRequest.class);
        adminService.updateConfig(request.getCodeLength(), request.getTtlSeconds());
        HttpUtil.sendJson(exchange, 200, new UpdatedResponse(true));
    }

    private void handleListUsers(HttpExchange exchange) throws Exception {
        List<UserSummary> users = adminService.listUsers().stream()
                .map(u -> new UserSummary(u.getId(), u.getLogin()))
                .toList();
        HttpUtil.sendJson(exchange, 200, users);
    }

    private void handleDeleteUser(HttpExchange exchange, String path) throws Exception {
        String idPart = path.substring("/api/admin/users/".length());
        long userId;
        try {
            userId = Long.parseLong(idPart);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid user id");
        }
        boolean deleted = adminService.deleteUser(userId);
        if (!deleted) {
            HttpUtil.sendError(exchange, 404, "User not found or cannot be deleted");
            return;
        }
        HttpUtil.sendJson(exchange, 200, new DeletedResponse(true));
    }
}
