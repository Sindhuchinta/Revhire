package com.revhire.service;

import com.revhire.dao.EmployerCompanyDao;
import com.revhire.util.Jdbc;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.ResultSet;

public class EmployerService {
    private static final Logger log = LogManager.getLogger(EmployerService.class);
    private final EmployerCompanyDao dao = new EmployerCompanyDao();

    public void createCompany(long userId, String name, String industry, String size, String desc, String website, String location) {
        Connection c = null;
        try {
            c = Jdbc.getConnection();
            dao.createCompany(c, userId, name, industry, size, desc, website, location);
            c.commit();
            log.info("Company profile created.");
        } catch (Exception e) {
            Jdbc.rollbackQuietly(c);
            log.error("Create company failed: {}", e.getMessage());
        } finally {
            Jdbc.closeQuietly(c);
        }
    }

    public void updateCompany(long userId, String name, String industry, String size, String desc, String website, String location) {
        Connection c = null;
        try {
            c = Jdbc.getConnection();
            dao.updateCompany(c, userId, name, industry, size, desc, website, location);
            c.commit();
            log.info("Company profile updated.");
        } catch (Exception e) {
            Jdbc.rollbackQuietly(c);
            log.error("Update company failed: {}", e.getMessage());
        } finally {
            Jdbc.closeQuietly(c);
        }
    }

    public void viewCompany(long userId) {
        Connection c = null;
        try {
            c = Jdbc.getConnection();
            try (ResultSet rs = dao.getCompany(c, userId)) {
                if (!rs.next()) { log.info("Company profile not found."); return; }
                log.info("Company: {}", rs.getString("company_name"));
                log.info("Industry: {}", rs.getString("industry"));
                log.info("Size: {}", rs.getString("company_size"));
                log.info("Website: {}", rs.getString("website"));
                log.info("Location: {}", rs.getString("location"));
                log.info("Description: {}", rs.getString("description"));
                log.info("Updated At: {}", rs.getTimestamp("updated_at"));
            }
            c.rollback();
        } catch (Exception e) {
            Jdbc.rollbackQuietly(c);
            log.error("View company failed: {}", e.getMessage());
        } finally {
            Jdbc.closeQuietly(c);
        }
    }
}
