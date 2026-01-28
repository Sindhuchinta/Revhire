package com.revhire.util;

import com.revhire.config.AppConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Jdbc {
    private static final Logger log = LogManager.getLogger(Jdbc.class);

    private Jdbc() {}

    public static Connection getConnection() throws SQLException {
        Connection c = DriverManager.getConnection(
                AppConfig.get("db.url"),
                AppConfig.get("db.user"),
                AppConfig.get("db.password")
        );
        c.setAutoCommit(false);
        return c;
    }

    public static void rollbackQuietly(Connection c) {
        if (c == null) return;
        try { c.rollback(); } catch (Exception e) { log.warn("Rollback failed: {}", e.getMessage()); }
    }

    public static void closeQuietly(Connection c) {
        if (c == null) return;
        try { c.close(); } catch (Exception e) { log.warn("Close failed: {}", e.getMessage()); }
    }
}
