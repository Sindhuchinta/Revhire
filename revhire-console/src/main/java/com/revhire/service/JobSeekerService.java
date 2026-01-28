package com.revhire.service;

import com.revhire.dao.JobSeekerProfileDao;
import com.revhire.util.Jdbc;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.ResultSet;

public class JobSeekerService {
    private static final Logger log = LogManager.getLogger(JobSeekerService.class);
    private final JobSeekerProfileDao dao = new JobSeekerProfileDao();

    public void createEmptyProfile(long userId) {
        Connection c = null;
        try {
            c = Jdbc.getConnection();
            dao.createEmpty(c, userId);
            c.commit();
        } catch (Exception e) {
            Jdbc.rollbackQuietly(c);
            log.error("Create profile failed: {}", e.getMessage());
        } finally {
            Jdbc.closeQuietly(c);
        }
    }

    public void updateProfile(long userId, String location, int expYears, String skills) {
        Connection c = null;
        try {
            c = Jdbc.getConnection();
            dao.upsertProfile(c, userId, location, expYears, skills);
            c.commit();
            log.info("Profile updated.");
        } catch (Exception e) {
            Jdbc.rollbackQuietly(c);
            log.error("Update profile failed: {}", e.getMessage());
        } finally {
            Jdbc.closeQuietly(c);
        }
    }

    public void saveResume(long userId, String resumeText) {
        Connection c = null;
        try {
            c = Jdbc.getConnection();
            dao.saveResume(c, userId, resumeText);
            c.commit();
            log.info("Resume saved.");
        } catch (Exception e) {
            Jdbc.rollbackQuietly(c);
            log.error("Save resume failed: {}", e.getMessage());
        } finally {
            Jdbc.closeQuietly(c);
        }
    }

    public void viewProfile(long userId) {
        Connection c = null;
        try {
            c = Jdbc.getConnection();
            try (ResultSet rs = dao.getProfile(c, userId)) {
                if (!rs.next()) { log.info("Profile not found."); return; }
                log.info("Location: {}", rs.getString("location"));
                log.info("Experience Years: {}", rs.getInt("experience_years"));
                log.info("Skills: {}", rs.getString("skills"));
                String resume = rs.getString("resume_text");
                if (resume == null || resume.isBlank()) log.info("Resume: (not created)");
                else log.info("Resume:\n{}", resume);
                log.info("Updated At: {}", rs.getTimestamp("updated_at"));
            }
            c.rollback();
        } catch (Exception e) {
            Jdbc.rollbackQuietly(c);
            log.error("View profile failed: {}", e.getMessage());
        } finally {
            Jdbc.closeQuietly(c);
        }
    }
}
