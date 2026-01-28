package com.revhire.service;

import com.revhire.dao.ApplicationDao;
import com.revhire.dao.NotificationDao;
import com.revhire.model.NotificationCategory;
import com.revhire.util.Jdbc;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.ResultSet;

public class ApplicationService {
    private static final Logger log = LogManager.getLogger(ApplicationService.class);

    private final ApplicationDao dao = new ApplicationDao();
    private final NotificationDao notificationDao = new NotificationDao();

    public long apply(long jobId, long jobSeekerId, String coverLetter) {
        Connection c = null;
        try {
            c = Jdbc.getConnection();
            long appId = dao.apply(c, jobId, jobSeekerId, coverLetter);

            notificationDao.create(c, jobSeekerId, NotificationCategory.APPLICATION,
                    "Applied successfully. applicationId=" + appId + ", jobId=" + jobId);

            c.commit();
            log.info("Applied successfully. applicationId={}", appId);
            return appId;
        } catch (Exception e) {
            Jdbc.rollbackQuietly(c);
            log.error("Apply failed: {}", e.getMessage());
            return -1;
        } finally {
            Jdbc.closeQuietly(c);
        }
    }

    public void myApplications(long jobSeekerId) {
        Connection c = null;
        try {
            c = Jdbc.getConnection();
            try (ResultSet rs = dao.listForJobSeeker(c, jobSeekerId)) {
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    log.info("appId={} | jobId={} | {} | status={} | appliedAt={} | updatedAt={}",
                            rs.getLong("application_id"),
                            rs.getLong("job_id"),
                            rs.getString("title"),
                            rs.getString("status"),
                            rs.getTimestamp("created_at"),
                            rs.getTimestamp("updated_at"));
                }
                if (!any) log.info("No applications yet.");
            }
            c.rollback();
        } catch (Exception e) {
            Jdbc.rollbackQuietly(c);
            log.error("List applications failed: {}", e.getMessage());
        } finally {
            Jdbc.closeQuietly(c);
        }
    }

    public void withdraw(long applicationId, long jobSeekerId) {
        Connection c = null;
        try {
            c = Jdbc.getConnection();
            dao.withdraw(c, applicationId, jobSeekerId);
            notificationDao.create(c, jobSeekerId, NotificationCategory.APPLICATION,
                    "Application withdrawn. applicationId=" + applicationId);
            c.commit();
            log.info("Withdraw request processed.");
        } catch (Exception e) {
            Jdbc.rollbackQuietly(c);
            log.error("Withdraw failed: {}", e.getMessage());
        } finally {
            Jdbc.closeQuietly(c);
        }
    }

    public void applicantsForJob(long employerId, long jobId) {
        Connection c = null;
        try {
            c = Jdbc.getConnection();
            try (ResultSet rs = dao.listApplicantsForJob(c, employerId, jobId)) {
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    log.info("appId={} | status={} | seekerId={} | {} | expYears={} | loc={} | skills={} | appliedAt={}",
                            rs.getLong("application_id"),
                            rs.getString("status"),
                            rs.getLong("user_id"),
                            rs.getString("full_name"),
                            rs.getInt("experience_years"),
                            rs.getString("location"),
                            rs.getString("skills"),
                            rs.getTimestamp("created_at"));
                }
                if (!any) log.info("No applicants for this job.");
            }
            c.rollback();
        } catch (Exception e) {
            Jdbc.rollbackQuietly(c);
            log.error("View applicants failed: {}", e.getMessage());
        } finally {
            Jdbc.closeQuietly(c);
        }
    }

    public void updateStatus(long employerId, long applicationId, String newStatus) {
        Connection c = null;
        try {
            c = Jdbc.getConnection();
            ApplicationDao.AppRow r = dao.findForEmployer(c, applicationId, employerId);
            if (r == null) { log.info("Application not found for your jobs."); return; }

            if ("WITHDRAWN".equals(r.status)) { log.info("Application already withdrawn."); return; }

            dao.setStatus(c, applicationId, newStatus);
            notificationDao.create(c, r.jobSeekerId, NotificationCategory.APPLICATION,
                    "Your applicationId=" + applicationId + " status updated to " + newStatus);

            c.commit();
            log.info("Status updated.");
        } catch (Exception e) {
            Jdbc.rollbackQuietly(c);
            log.error("Update status failed: {}", e.getMessage());
        } finally {
            Jdbc.closeQuietly(c);
        }
    }
}
