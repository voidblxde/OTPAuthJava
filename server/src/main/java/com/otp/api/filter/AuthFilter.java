package com.otp.api.filter;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.otp.api.HttpUtil;
import com.otp.dao.UserDao;
import com.otp.model.Role;
import com.otp.util.JwtUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public class AuthFilter implements HttpHandler {
    private static final Logger logger = LoggerFactory.getLogger(AuthFilter.class);

    private final AuthenticatedHandler delegate;
    private final JwtUtil jwtUtil;
    private final UserDao userDao;
    private final Set<Role> allowedRoles;

    public AuthFilter(AuthenticatedHandler delegate, JwtUtil jwtUtil, UserDao userDao, Role... allowedRoles) {
        this.delegate = delegate;
        this.jwtUtil = jwtUtil;
        this.userDao = userDao;
        this.allowedRoles = Arrays.stream(allowedRoles).collect(Collectors.toSet());
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String authHeader = exchange.getRequestHeaders().getFirst("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            HttpUtil.sendError(exchange, 401, "Missing or invalid Authorization header");
            return;
        }

        String token = authHeader.substring("Bearer ".length()).trim();
        try {
            DecodedJWT jwt = jwtUtil.verify(token);
            Role role = jwtUtil.extractRole(jwt);
            if (!allowedRoles.contains(role)) {
                HttpUtil.sendError(exchange, 403, "Insufficient permissions");
                return;
            }

            String login = jwtUtil.extractLogin(jwt);
            var userOpt = userDao.findByLogin(login);
            if (userOpt.isEmpty()) {
                HttpUtil.sendError(exchange, 401, "User not found");
                return;
            }

            AuthContext context = new AuthContext(login, role, userOpt.get().getId());
            delegate.handle(exchange, context);
        } catch (JWTVerificationException e) {
            logger.warn("JWT verification failed: {}", e.getMessage());
            HttpUtil.sendError(exchange, 401, "Invalid or expired token");
        } catch (Exception e) {
            logger.error("Authorization error", e);
            HttpUtil.sendError(exchange, 500, "Internal server error");
        }
    }
}
