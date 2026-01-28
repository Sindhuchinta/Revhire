package com.revhire.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.InputStream;
import java.util.Properties;

public final class AppConfig {
    private static final Logger log = LogManager.getLogger(AppConfig.class);
    private static final Properties props = new Properties();

    static {
        try (InputStream in = AppConfig.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (in == null) throw new IllegalStateException("application.properties not found");
            props.load(in);
        } catch (Exception e) {
            log.error("Failed to load config", e);
            throw new RuntimeException(e);
        }
    }

    private AppConfig() {}

    public static String get(String key) {
        String v = props.getProperty(key);
        if (v == null || v.isBlank()) throw new IllegalStateException("Missing config: " + key);
        return v.trim();
    }
}
