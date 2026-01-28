package com.revhire.service;

import com.revhire.dao.SecurityDao;
import com.revhire.dao.UserDao;
import com.revhire.model.Role;
import com.revhire.model.User;
import com.revhire.util.ConnectionProvider;
import com.revhire.util.Jdbc;
import com.revhire.util.PasswordUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.ResultSet;

public class AuthService {
    private static final Logger log = LogManager.getLogger(AuthService.class);
    private static final int MAX_FAILED = 5;

    private final UserDao userDao;
    private final SecurityDao securityDao;
    private final ConnectionProvider connectionProvider;

    public AuthService() {
        this(new UserDao(), new SecurityDao(), Jdbc::getConnection);
    }

    public AuthService(UserDao userDao, SecurityDao securityDao, ConnectionProvider connectionProvider) {
        this.userDao = userDao;
        this.securityDao = securityDao;
        this.connectionProvider = connectionProvider;
    }

    public User register(Role role, String fullName, String email, String phone, String password,
                         int q1, String a1, int q2, String a2) {
        Connection c = null;
        try {
            c = connectionProvider.get();
            long userId = userDao.insert(c, role, fullName, email, phone, PasswordUtil.hash(password));
            securityDao.saveAnswer(c, userId, q1, PasswordUtil.hash(a1));
            securityDao.saveAnswer(c, userId, q2, PasswordUtil.hash(a2));
            c.commit();
            log.info("Registration success. You can login now.");
            return userDao.findByLogin(c, email);
        } catch (Exception e) {
            Jdbc.rollbackQuietly(c);
            log.error("Registration failed: {}", e.getMessage());
            return null;
        } finally {
            Jdbc.closeQuietly(c);
        }
    }

    public void showQuestions() {
        Connection c = null;
        try {
            c = connectionProvider.get();
            try (ResultSet rs = securityDao.listQuestions(c)) {
                while (rs.next()) {
                    log.info("{}: {}", rs.getInt("question_id"), rs.getString("question_text"));
                }
            }
            c.rollback();
        } catch (Exception e) {
            Jdbc.rollbackQuietly(c);
            log.error("Failed to load questions: {}", e.getMessage());
        } finally {
            Jdbc.closeQuietly(c);
        }
    }

    public User login(String login, String password) {
        Connection c = null;
        try {
            c = connectionProvider.get();
            User u = userDao.findByLogin(c, login);
            if (u == null) { log.info("User not found."); return null; }
            if (u.isLocked()) { log.info("Account locked due to failed attempts."); return null; }

            String hash = userDao.getPasswordHash(c, u.getUserId());
            if (!PasswordUtil.matches(password, hash)) {
                userDao.incFailedAttempts(c, u.getUserId());
                int failed = userDao.getFailedAttempts(c, u.getUserId());
                if (failed >= MAX_FAILED) {
                    userDao.lock(c, u.getUserId());
                    log.info("Too many attempts. Account locked.");
                } else {
                    log.info("Invalid password. Attempts left: {}", (MAX_FAILED - failed));
                }
                c.commit();
                return null;
            }

            userDao.resetFailedAttempts(c, u.getUserId());
            c.commit();
            log.info("Login successful. Welcome, {}!", u.getFullName());
            return u;
        } catch (Exception e) {
            Jdbc.rollbackQuietly(c);
            log.error("Login failed: {}", e.getMessage());
            return null;
        } finally {
            Jdbc.closeQuietly(c);
        }
    }

    public boolean changePassword(long userId, String currentPassword, String newPassword) {
        Connection c = null;
        try {
            c = connectionProvider.get();
            String hash = userDao.getPasswordHash(c, userId);
            if (!PasswordUtil.matches(currentPassword, hash)) {
                log.info("Current password is incorrect.");
                return false;
            }
            userDao.updatePassword(c, userId, PasswordUtil.hash(newPassword));
            c.commit();
            log.info("Password changed successfully.");
            return true;
        } catch (Exception e) {
            Jdbc.rollbackQuietly(c);
            log.error("Change password failed: {}", e.getMessage());
            return false;
        } finally {
            Jdbc.closeQuietly(c);
        }
    }

    public boolean resetPasswordWithSecurity(String login, int q1, String a1, int q2, String a2, String newPassword) {
        Connection c = null;
        try {
            c = connectionProvider.get();
            User u = userDao.findByLogin(c, login);
            if (u == null) { log.info("User not found."); return false; }

            String h1 = securityDao.getAnswerHash(c, u.getUserId(), q1);
            String h2 = securityDao.getAnswerHash(c, u.getUserId(), q2);
            if (h1 == null || h2 == null) { log.info("Security answers not set."); return false; }

            if (!PasswordUtil.matches(a1, h1) || !PasswordUtil.matches(a2, h2)) {
                log.info("Security answers mismatch.");
                return false;
            }

            userDao.updatePassword(c, u.getUserId(), PasswordUtil.hash(newPassword));
            c.commit();
            log.info("Password reset successful. Please login.");
            return true;
        } catch (Exception e) {
            Jdbc.rollbackQuietly(c);
            log.error("Reset password failed: {}", e.getMessage());
            return false;
        } finally {
            Jdbc.closeQuietly(c);
        }
    }
}
