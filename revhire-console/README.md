# RevHire Console (Java + JDBC + MySQL + Log4j2 + JUnit)

A console-based **Job Portal** that connects **Job Seekers** and **Employers**.

## Features

### Job Seeker
- Register & Login
- Update Profile (location, experience years, skills)
- Create/Update **text resume** (structured)
- Search Jobs (filters: role/title, location, experience, company)
- Apply for Job (using saved resume + optional cover letter)
- View Application Status
- Withdraw Application
- Notifications (view + mark read)
- Change Password + Forgot Password (security questions)

### Employer
- Register & Login
- Create/Update Company Profile
- Create Job Posting
- View My Job Postings
- Open/Close Job
- View Applicants for a Job
- Shortlist/Reject Applications
- Notifications (view + mark read)
- Change Password

## Architecture (Layered Design)
- **UI Layer**: `ConsoleApp.java` (menus + input, no DB logic)
- **Service Layer**: business rules + validations + transactions
- **DAO Layer**: JDBC + SQL only (PreparedStatement, ResultSet mapping)
- **MySQL**: tables + foreign keys
- Cross-cutting: Log4j2, AppConfig, Jdbc utility, JUnit tests

Diagrams:
- `docs/RevHire_Architecture_Colored.png`
- `docs/RevHire_ERD_Colored.png`

## Setup (MySQL)

1) Create DB
```sql
CREATE DATABASE IF NOT EXISTS revhire;
```

2) Run schema
- Open `db/schema.sql` and execute inside the `revhire` database.

3) Update DB credentials
- `src/main/resources/application.properties`

## Run

### IntelliJ
Run the main class:
- `com.revhire.App`

### Maven
```bash
mvn clean package
mvn -q exec:java -Dexec.mainClass=com.revhire.App
```

## Testing (No DB data pollution)

### DAO tests (JUnit + Mockito)
DAO tests **mock JDBC** (`Connection`, `PreparedStatement`, `ResultSet`) so:
- ✅ verifies PreparedStatement usage (critical)
- ✅ no real database connection
- ✅ no data is inserted/updated in your MySQL

### Service tests (JUnit + Mockito)
Service tests mock DAOs + provide a mocked Connection via `ConnectionProvider` so:
- ✅ business rules are tested
- ✅ commit/rollback logic can be verified
- ✅ no real DB writes

Run tests + coverage report:
```bash
mvn clean test
```

Coverage report:
- `target/site/jacoco/index.html`

## Phase-1 Review Checklist Mapping

This project supports the checklist items:
- Core Features (Job Seeker + Employer + Common): Implemented via UI menus + services + DAOs
- Technical Standards:
  - Separation of concerns (UI vs Service vs DAO)
  - PreparedStatements everywhere (DAO)
  - Password hashing (BCrypt)
  - Logging via Log4j2 (console + file)
- Testing & Docs:
  - JUnit + Mockito tests
  - ERD + Architecture diagrams in /docs
