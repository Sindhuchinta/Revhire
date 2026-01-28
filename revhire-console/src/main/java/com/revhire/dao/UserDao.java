package com.revhire.dao;

import com.revhire.model.Role;
import com.revhire.model.User;

import java.sql.*;

public class UserDao {
    public long insert(Connection c, Role role, String fullName, String email, String phone, String passwordHash) throws SQLException {
        String sql = "INSERT INTO users(role, full_name, email, phone, password_hash) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, role.name());
            ps.setString(2, fullName);
            ps.setString(3, email);
            ps.setString(4, phone);
            ps.setString(5, passwordHash);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        throw new SQLException("Insert user failed");
    }

    public User findByLogin(Connection c, String login) throws SQLException {
        String sql = "SELECT user_id, role, full_name, email, phone, is_locked FROM users WHERE email=? OR phone=?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new User(
                        rs.getLong("user_id"),
                        Role.valueOf(rs.getString("role")),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getBoolean("is_locked")
                );
            }
        }
    }

    public String getPasswordHash(Connection c, long userId) throws SQLException {
        String sql = "SELECT password_hash FROM users WHERE user_id=?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return rs.getString(1);
            }
        }
    }

    public void updatePassword(Connection c, long userId, String newHash) throws SQLException {
        String sql = "UPDATE users SET password_hash=? WHERE user_id=?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, newHash);
            ps.setLong(2, userId);
            ps.executeUpdate();
        }
    }

    public void incFailedAttempts(Connection c, long userId) throws SQLException {
        String sql = "UPDATE users SET failed_attempts = failed_attempts + 1 WHERE user_id=?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.executeUpdate();
        }
    }

    public int getFailedAttempts(Connection c, long userId) throws SQLException {
        String sql = "SELECT failed_attempts FROM users WHERE user_id=?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return 0;
                return rs.getInt(1);
            }
        }
    }

    public void resetFailedAttempts(Connection c, long userId) throws SQLException {
        String sql = "UPDATE users SET failed_attempts=0 WHERE user_id=?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.executeUpdate();
        }
    }

    public void lock(Connection c, long userId) throws SQLException {
        String sql = "UPDATE users SET is_locked=TRUE WHERE user_id=?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.executeUpdate();
        }
    }
}
