package com.revhire.service;

import com.revhire.dao.NotificationDao;
import com.revhire.util.Jdbc;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.ResultSet;

public class NotificationService {
    private static final Logger log = LogManager.getLogger(NotificationService.class);
    private final NotificationDao dao = new NotificationDao();

    public void listRecent(long userId) {
        Connection c = null;
        try {
            c = Jdbc.getConnection();
            try (ResultSet rs = dao.listRecent(c, userId, 20)) {
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    log.info("{} | {} | {} | read={} | {}",
                            rs.getLong("notification_id"),
                            rs.getString("category"),
                            rs.getString("message"),
                            rs.getBoolean("is_read"),
                            rs.getTimestamp("created_at"));
                }
                if (!any) log.info("No notifications.");
            }
            c.rollback();
        } catch (Exception e) {
            Jdbc.rollbackQuietly(c);
            log.error("List notifications failed: {}", e.getMessage());
        } finally {
            Jdbc.closeQuietly(c);
        }
    }

    public void markAllRead(long userId) {
        Connection c = null;
        try {
            c = Jdbc.getConnection();
            dao.markAllRead(c, userId);
            c.commit();
            log.info("All notifications marked as read.");
        } catch (Exception e) {
            Jdbc.rollbackQuietly(c);
            log.error("Mark read failed: {}", e.getMessage());
        } finally {
            Jdbc.closeQuietly(c);
        }
    }
}
