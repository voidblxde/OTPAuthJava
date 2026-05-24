package com.otp;



import com.otp.api.filter.AuthFilter;

import com.otp.api.filter.CorsFilter;

import com.otp.api.filter.RequestLoggingFilter;

import com.otp.api.handler.AdminHandler;

import com.otp.api.handler.AuthHandler;

import com.otp.api.handler.OtpHandler;

import com.otp.dao.DbConnection;

import com.otp.dao.OtpCodeDao;

import com.otp.dao.OtpConfigDao;

import com.otp.dao.UserDao;

import com.otp.model.Role;

import com.otp.service.AdminService;

import com.otp.service.AuthService;

import com.otp.service.DeliveryService;

import com.otp.service.OtpService;

import com.otp.service.SchedulerService;

import com.otp.util.ConfigLoader;

import com.otp.util.JwtUtil;

import com.sun.net.httpserver.HttpHandler;

import com.sun.net.httpserver.HttpServer;

import org.slf4j.Logger;

import org.slf4j.LoggerFactory;



import java.io.IOException;

import java.net.InetSocketAddress;

import java.nio.file.Path;

import java.util.Properties;

import java.util.concurrent.Executors;



public class App {

    private static final Logger logger = LoggerFactory.getLogger(App.class);



    public static void main(String[] args) throws IOException {

        Properties config = ConfigLoader.load();

        DbConnection.init(config);



        UserDao userDao = new UserDao();

        OtpConfigDao otpConfigDao = new OtpConfigDao();

        OtpCodeDao otpCodeDao = new OtpCodeDao();



        JwtUtil jwtUtil = new JwtUtil(

                config.getProperty("jwt.secret"),

                ConfigLoader.getLong(config, "jwt.expiration.seconds", 3600));



        Path projectRoot = Path.of(System.getProperty("user.dir"));

        DeliveryService deliveryService = new DeliveryService(config, projectRoot);

        AuthService authService = new AuthService(userDao, jwtUtil);

        OtpService otpService = new OtpService(otpConfigDao, otpCodeDao, deliveryService);

        AdminService adminService = new AdminService(otpConfigDao, userDao);



        long cleanupInterval = ConfigLoader.getLong(config, "scheduler.otp.cleanup.interval.seconds", 60);

        SchedulerService schedulerService = new SchedulerService(otpCodeDao, cleanupInterval);

        schedulerService.start();



        String corsOrigins = config.getProperty("cors.allowed.origins", "http://localhost:5173");

        int port = ConfigLoader.getInt(config, "server.port", 8080);

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.setExecutor(Executors.newFixedThreadPool(10));



        server.createContext("/api/auth", apiChain(new AuthHandler(authService), corsOrigins, jwtUtil));

        server.createContext("/api/otp", apiChain(new AuthFilter(

                new OtpHandler(otpService), jwtUtil, userDao, Role.USER, Role.ADMIN), corsOrigins, jwtUtil));

        server.createContext("/api/admin", apiChain(new AuthFilter(

                new AdminHandler(adminService), jwtUtil, userDao, Role.ADMIN), corsOrigins, jwtUtil));



        Runtime.getRuntime().addShutdownHook(new Thread(() -> {

            logger.info("Shutting down...");

            schedulerService.stop();

            server.stop(0);

            DbConnection.shutdown();

        }));



        server.start();

        logger.info("OTP Authentication Service started on port {}", port);

    }



    private static HttpHandler apiChain(HttpHandler handler, String corsOrigins, JwtUtil jwtUtil) {

        return new RequestLoggingFilter(new CorsFilter(handler, corsOrigins), jwtUtil);

    }

}

