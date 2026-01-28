package com.revhire.ui;

import com.revhire.model.Role;
import com.revhire.model.User;
import com.revhire.service.*;
import com.revhire.util.ResumeUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Date;
import java.time.LocalDate;
import java.util.Scanner;

public class ConsoleApp {
    private static final Logger log = LogManager.getLogger(ConsoleApp.class);

    private final AuthService authService = new AuthService();
    private final JobSeekerService jobSeekerService = new JobSeekerService();
    private final EmployerService employerService = new EmployerService();
    private final JobService jobService = new JobService();
    private final ApplicationService applicationService = new ApplicationService();
    private final NotificationService notificationService = new NotificationService();

    private final Scanner sc = new Scanner(System.in);

    public void start() {
        log.info("=== Welcome to RevHire (Console Job Portal) ===");
        while (true) {
            log.info("1) Register Job Seeker");
            log.info("2) Register Employer");
            log.info("3) Login");
            log.info("4) Forgot Password");
            log.info("5) Exit");
            log.info("Choose: ");
            String ch = sc.nextLine().trim();

            switch (ch) {
                case "1" -> register(Role.JOB_SEEKER);
                case "2" -> register(Role.EMPLOYER);
                case "3" -> {
                    User u = login();
                    if (u != null) home(u);
                }
                case "4" -> forgotPassword();
                case "5" -> { log.info("Bye!"); return; }
                default -> log.info("Invalid option.");
            }
        }
    }

    private void register(Role role) {
        log.info("--- Registration ({}) ---", role);
        String fullName = ask("Full name");
        String email = ask("Email");
        String phone = ask("Phone");
        String password = ask("Password");

        log.info("Choose 2 security questions (for password reset). Available questions:");
        authService.showQuestions();
        int q1 = askInt("Question 1 id");
        String a1 = ask("Answer 1");
        int q2 = askInt("Question 2 id");
        String a2 = ask("Answer 2");

        User u = authService.register(role, fullName, email, phone, password, q1, a1, q2, a2);
        if (u == null) return;

        if (role == Role.JOB_SEEKER) {
            jobSeekerService.createEmptyProfile(u.getUserId());
            log.info("Job seeker profile initialized.");
        } else {
            log.info("Now create company profile after login (recommended).");
        }
    }

    private User login() {
        log.info("--- Login ---");
        String login = ask("Email/Phone");
        String password = ask("Password");
        return authService.login(login, password);
    }

    private void forgotPassword() {
        log.info("--- Forgot Password ---");
        String login = ask("Email/Phone");
        log.info("Answer your security questions:");
        authService.showQuestions();
        int q1 = askInt("Question 1 id");
        String a1 = ask("Answer 1");
        int q2 = askInt("Question 2 id");
        String a2 = ask("Answer 2");
        String newPass = ask("New password");
        authService.resetPasswordWithSecurity(login, q1, a1, q2, a2, newPass);
    }

    private void home(User u) {
        if (u.getRole() == Role.JOB_SEEKER) jobSeekerHome(u);
        else employerHome(u);
    }

    private void jobSeekerHome(User u) {
        log.info("=== Job Seeker Home: {} ===", u.getFullName());
        while (true) {
            log.info("");
            log.info("1) View Profile + Resume");
            log.info("2) Update Profile (location, exp years, skills)");
            log.info("3) Create/Update Resume (structured text)");
            log.info("4) Search Jobs");
            log.info("5) Apply for Job");
            log.info("6) My Applications");
            log.info("7) Withdraw Application");
            log.info("8) Notifications");
            log.info("9) Mark Notifications Read");
            log.info("10) Change Password");
            log.info("11) Logout");
            log.info("Choose: ");
            String ch = sc.nextLine().trim();

            switch (ch) {
                case "1" -> jobSeekerService.viewProfile(u.getUserId());
                case "2" -> updateJsProfile(u);
                case "3" -> updateResume(u);
                case "4" -> searchJobs();
                case "5" -> applyJob(u);
                case "6" -> applicationService.myApplications(u.getUserId());
                case "7" -> withdraw(u);
                case "8" -> notificationService.listRecent(u.getUserId());
                case "9" -> notificationService.markAllRead(u.getUserId());
                case "10" -> changePassword(u);
                case "11" -> { log.info("Logged out."); return; }
                default -> log.info("Invalid option.");
            }
        }
    }

    private void employerHome(User u) {
        log.info("=== Employer Home: {} ===", u.getFullName());
        while (true) {
            log.info("");
            log.info("1) View Company Profile");
            log.info("2) Create/Update Company Profile");
            log.info("3) Create Job Posting");
            log.info("4) View My Job Postings");
            log.info("5) Close Job");
            log.info("6) Reopen Job");
            log.info("7) View Applicants For Job");
            log.info("8) Shortlist Application");
            log.info("9) Reject Application");
            log.info("10) Notifications");
            log.info("11) Mark Notifications Read");
            log.info("12) Change Password");
            log.info("13) Logout");
            log.info("Choose: ");
            String ch = sc.nextLine().trim();

            switch (ch) {
                case "1" -> employerService.viewCompany(u.getUserId());
                case "2" -> upsertCompany(u);
                case "3" -> createJob(u);
                case "4" -> jobService.listMyJobs(u.getUserId());
                case "5" -> jobService.closeJob(u.getUserId(), askLong("jobId"));
                case "6" -> jobService.openJob(u.getUserId(), askLong("jobId"));
                case "7" -> applicationService.applicantsForJob(u.getUserId(), askLong("jobId"));
                case "8" -> applicationService.updateStatus(u.getUserId(), askLong("applicationId"), "SHORTLISTED");
                case "9" -> applicationService.updateStatus(u.getUserId(), askLong("applicationId"), "REJECTED");
                case "10" -> notificationService.listRecent(u.getUserId());
                case "11" -> notificationService.markAllRead(u.getUserId());
                case "12" -> changePassword(u);
                case "13" -> { log.info("Logged out."); return; }
                default -> log.info("Invalid option.");
            }
        }
    }

    private void updateJsProfile(User u) {
        log.info("--- Update Profile ---");
        String location = ask("Location");
        int exp = askInt("Experience years");
        String skills = ask("Skills (comma separated)");
        jobSeekerService.updateProfile(u.getUserId(), location, exp, skills);
    }

    private void updateResume(User u) {
        log.info("--- Resume Builder (text) ---");
        String obj = askMultiline("Objective (type END on new line to finish)");
        String edu = askMultiline("Education (type END)");
        String exp = askMultiline("Experience (type END)");
        String skills = askMultiline("Skills (type END)");
        String proj = askMultiline("Projects (type END)");
        String resume = ResumeUtil.build(obj, edu, exp, skills, proj);
        jobSeekerService.saveResume(u.getUserId(), resume);
    }

    private void searchJobs() {
        log.info("--- Search Jobs ---");
        String roleTitle = askOptional("Job role/title (optional)");
        String location = askOptional("Location (optional)");
        Integer exp = askOptionalInt("Experience years (optional)");
        String company = askOptional("Company name (optional)");
        Integer salaryMin = askOptionalInt("Minimum salary expectation (optional)");
        String jobType = askOptional("Job type (FULL_TIME/PART_TIME/INTERN/CONTRACT) optional");
        jobService.searchJobs(roleTitle, location, exp, company, salaryMin, jobType);
    }

    private void applyJob(User u) {
        log.info("--- Apply ---");
        long jobId = askLong("jobId");
        if (!jobService.jobIsOpen(jobId)) {
            log.info("Job is not open or not found.");
            return;
        }
        String cover = askOptional("Cover letter (optional)");
        applicationService.apply(jobId, u.getUserId(), cover);
    }

    private void withdraw(User u) {
        log.info("--- Withdraw Application ---");
        long appId = askLong("applicationId");
        applicationService.withdraw(appId, u.getUserId());
    }

    private void upsertCompany(User u) {
        log.info("--- Company Profile ---");
        String name = ask("Company name");
        String industry = askOptional("Industry");
        String size = askOptional("Company size");
        String desc = askOptional("Description");
        String website = askOptional("Website");
        String loc = askOptional("Location");
        employerService.createCompany(u.getUserId(), name, industry, size, desc, website, loc);
        log.info("If company already exists, use UPDATE by rerun after deleting row or update in DB (simple demo).");
    }

    private void createJob(User u) {
        log.info("--- Create Job ---");
        String title = ask("Title");
        String desc = askMultiline("Description (type END)");
        String skills = askOptional("Skills (comma separated)");
        int minExp = askInt("Min experience years");
        String education = askOptional("Education (optional)");
        String location = askOptional("Location (optional)");
        Integer salMin = askOptionalInt("Salary min (optional)");
        Integer salMax = askOptionalInt("Salary max (optional)");
        String type = ask("Job type (FULL_TIME/PART_TIME/INTERN/CONTRACT)");
        String dl = askOptional("Deadline (YYYY-MM-DD) optional");

        Date deadline = null;
        if (dl != null && !dl.isBlank()) {
            deadline = Date.valueOf(LocalDate.parse(dl.trim()));
        }

        jobService.createJob(u.getUserId(), title, desc, skills, minExp, education, location, salMin, salMax, type, deadline);
    }

    private void changePassword(User u) {
        log.info("--- Change Password ---");
        String cur = ask("Current password");
        String nxt = ask("New password");
        authService.changePassword(u.getUserId(), cur, nxt);
    }

    private String ask(String label) {
        log.info("{}: ", label);
        return sc.nextLine().trim();
    }

    private String askOptional(String label) {
        log.info("{}: ", label);
        return sc.nextLine().trim();
    }

    private Integer askOptionalInt(String label) {
        String s = askOptional(label);
        if (s == null || s.isBlank()) return null;
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return null; }
    }

    private int askInt(String label) {
        while (true) {
            String s = ask(label);
            try { return Integer.parseInt(s); } catch (Exception e) { log.info("Enter valid integer."); }
        }
    }

    private long askLong(String label) {
        while (true) {
            String s = ask(label);
            try { return Long.parseLong(s); } catch (Exception e) { log.info("Enter valid number."); }
        }
    }

    private String askMultiline(String label) {
        log.info("{}:", label);
        StringBuilder sb = new StringBuilder();
        while (true) {
            String line = sc.nextLine();
            if ("END".equalsIgnoreCase(line.trim())) break;
            sb.append(line).append("\n");
        }
        return sb.toString().trim();
    }
}
