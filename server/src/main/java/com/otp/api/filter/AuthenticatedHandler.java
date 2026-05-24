package com.otp.api.filter;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;

@FunctionalInterface
public interface AuthenticatedHandler {
    void handle(HttpExchange exchange, AuthContext authContext) throws IOException;
}
