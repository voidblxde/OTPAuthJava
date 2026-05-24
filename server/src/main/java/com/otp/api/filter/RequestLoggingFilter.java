package com.otp.api.filter;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.otp.util.JwtUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class RequestLoggingFilter implements HttpHandler {
    private static final Logger logger = LoggerFactory.getLogger(RequestLoggingFilter.class);

    private final HttpHandler delegate;
    private final JwtUtil jwtUtil;

    public RequestLoggingFilter(HttpHandler delegate) {
        this(delegate, null);
    }

    public RequestLoggingFilter(HttpHandler delegate, JwtUtil jwtUtil) {
        this.delegate = delegate;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        long start = System.currentTimeMillis();
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        String client = exchange.getRemoteAddress().getAddress().getHostAddress();
        String user = resolveUser(exchange);

        logger.info("API request: method={} path={} client={} user={}", method, path, client, user);

        try {
            delegate.handle(exchange);
        } catch (IOException e) {
            logger.error("API request failed: method={} path={} user={} error={}", method, path, user, e.getMessage());
            throw e;
        } finally {
            long duration = System.currentTimeMillis() - start;
            int status = exchange.getResponseCode();
            logger.info("API response: method={} path={} status={} durationMs={} user={}",
                    method, path, status > 0 ? status : "-", duration, user);
        }
    }

    private String resolveUser(HttpExchange exchange) {
        if (jwtUtil == null) {
            return "-";
        }
        String authHeader = exchange.getRequestHeaders().getFirst("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return "-";
        }
        try {
            DecodedJWT jwt = jwtUtil.verify(authHeader.substring(7).trim());
            return jwtUtil.extractLogin(jwt) + "/" + jwtUtil.extractRole(jwt);
        } catch (Exception e) {
            return "invalid-token";
        }
    }
}
