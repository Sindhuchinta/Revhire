package com.revhire.service;

import com.revhire.dao.JobDao;
import com.revhire.util.ConnectionProvider;
import com.revhire.util.Jdbc;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;

public class JobService {
    private static final Logger log = LogManager.getLogger(JobService.class);

    private final JobDao jobDao;
    private final ConnectionProvider connectionProvider;

    public JobService() {
        this(new JobDao(), Jdbc::getConnection);
    }

    public JobService(JobDao jobDao, ConnectionProvider connectionProvider) {
        this.jobDao = jobDao;
        this.connectionProvider = connectionProvider;
    }

    public long createJob(long employerId, String title, String desc, String skills, int minExp, String education,
                          String location, Integer salaryMin, Integer salaryMax, String jobType, Date deadline) {
        Connection c = null;
        try {
            c = connectionProvider.get();
            long jobId = jobDao.create(c, employerId, title, desc, skills, minExp, education, location, salaryMin, salaryMax, jobType, deadline);
            c.commit();
            log.info("Job created. jobId={}", jobId);
            return jobId;
        } catch (Exception e) {
            Jdbc.rollbackQuietly(c);
            log.error("Create job failed: {}", e.getMessage());
            return -1;
        } finally {
            Jdbc.closeQuietly(c);
        }
    }

    public void listMyJobs(long employerId) {
        Connection c = null;
        try {
            c = connectionProvider.get();
            try (ResultSet rs = jobDao.listByEmployer(c, employerId)) {
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    log.info("jobId={} | {} | {} | {} | status={} | {}",
                            rs.getLong("job_id"),
                            rs.getString("title"),
                            rs.getString("location"),
                            rs.getString("job_type"),
                            rs.getString("status"),
                            rs.getTimestamp("created_at"));
                }
                if (!any) log.info("No jobs posted yet.");
            }
            c.rollback();
        } catch (Exception e) {
            Jdbc.rollbackQuietly(c);
            log.error("List jobs failed: {}", e.getMessage());
        } finally {
            Jdbc.closeQuietly(c);
        }
    }

    public void closeJob(long employerId, long jobId) {
        setStatus(employerId, jobId, "CLOSED");
    }

    public void openJob(long employerId, long jobId) {
        setStatus(employerId, jobId, "OPEN");
    }

    private void setStatus(long employerId, long jobId, String status) {
        Connection c = null;
        try {
            c = connectionProvider.get();
            jobDao.setStatus(c, jobId, employerId, status);
            c.commit();
            log.info("Job status updated to {}.", status);
        } catch (Exception e) {
            Jdbc.rollbackQuietly(c);
            log.error("Update job status failed: {}", e.getMessage());
        } finally {
            Jdbc.closeQuietly(c);
        }
    }

    public void searchJobs(String roleTitle, String location, Integer expYears, String company, Integer salaryMin, String jobType) {
        Connection c = null;
        try {
            c = connectionProvider.get();
            try (ResultSet rs = jobDao.searchOpen(c, roleTitle, location, expYears, company, salaryMin, jobType)) {
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    log.info("jobId={} | {} | company={} | loc={} | exp<= {} | salary={} - {} | type={} | deadline={}",
                            rs.getLong("job_id"),
                            rs.getString("title"),
                            rs.getString("company_name"),
                            rs.getString("location"),
                            rs.getInt("min_experience_years"),
                            rs.getObject("salary_min"),
                            rs.getObject("salary_max"),
                            rs.getString("job_type"),
                            rs.getObject("deadline"));
                }
                if (!any) log.info("No matching jobs.");
            }
            c.rollback();
        } catch (Exception e) {
            Jdbc.rollbackQuietly(c);
            log.error("Search jobs failed: {}", e.getMessage());
        } finally {
            Jdbc.closeQuietly(c);
        }
    }

    public boolean jobIsOpen(long jobId) {
        Connection c = null;
        try {
            c = connectionProvider.get();
            boolean ok = jobDao.existsOpenJob(c, jobId);
            c.rollback();
            return ok;
        } catch (Exception e) {
            Jdbc.rollbackQuietly(c);
            return false;
        } finally {
            Jdbc.closeQuietly(c);
        }
    }
}
