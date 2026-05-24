package com.otp.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ConfigLoader {
    private ConfigLoader() {
    }

    public static Properties load() {
        return loadResource("application.properties");
    }

    public static Properties loadSmsProperties() {
        return loadResource("sms.properties");
    }

    private static Properties loadResource(String resourceName) {
        Properties props = new Properties();
        try (InputStream is = ConfigLoader.class.getClassLoader().getResourceAsStream(resourceName)) {
            if (is == null) {
                throw new IllegalStateException(resourceName + " not found on classpath");
            }
            props.load(is);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load " + resourceName, e);
        }
        if ("application.properties".equals(resourceName)) {
            applyEnvOverrides(props);
        }
        return props;
    }

    private static void applyEnvOverrides(Properties props) {
        overrideFromEnv(props, "DB_URL", "db.url");
        overrideFromEnv(props, "DB_USERNAME", "db.username");
        overrideFromEnv(props, "DB_PASSWORD", "db.password");
        overrideFromEnv(props, "JWT_SECRET", "jwt.secret");
    }

    private static void overrideFromEnv(Properties props, String envKey, String propKey) {
        String value = System.getenv(envKey);
        if (value != null && !value.isBlank()) {
            props.setProperty(propKey, value.trim());
        }
    }

    public static int getInt(Properties props, String key, int defaultValue) {
        String value = props.getProperty(key);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return Integer.parseInt(value.trim());
    }

    public static long getLong(Properties props, String key, long defaultValue) {
        String value = props.getProperty(key);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return Long.parseLong(value.trim());
    }
}
