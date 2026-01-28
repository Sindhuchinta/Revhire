package com.revhire.dao;

import com.revhire.model.NotificationCategory;

import java.sql.*;

public class NotificationDao {

    public void create(Connection c, long userId, NotificationCategory category, String message) throws SQLException {
        String sql = "INSERT INTO notifications(user_id, category, message) VALUES(?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setString(2, category.name());
            ps.setString(3, message);
            ps.executeUpdate();
        }
    }

    public ResultSet listRecent(Connection c, long userId, int limit) throws SQLException {
        String sql = "SELECT notification_id, category, message, is_read, created_at FROM notifications WHERE user_id=? ORDER BY created_at DESC LIMIT ?";
        PreparedStatement ps = c.prepareStatement(sql);
        ps.setLong(1, userId);
        ps.setInt(2, limit);
        return ps.executeQuery();
    }

    public void markAllRead(Connection c, long userId) throws SQLException {
        String sql = "UPDATE notifications SET is_read=TRUE WHERE user_id=?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.executeUpdate();
        }
    }
}
