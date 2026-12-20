# CampusCare — Complete Project Report & Technical Reference

**Project Title:** CampusCare — Smart Campus Portal & Grievance Management System  
**Tagline:** *Your Voice, Our Priority.*  
**Repository:** https://github.com/theashokjagarwal/CAMPUSCARE  
**Type:** BCA Final-Year Full-Stack Java Web Application  
**Tech Stack:** Java 21 · Spring Boot 3.3.5 · Spring Security · Spring Data JPA · Hibernate · MySQL · OpenPDF · HTML5 · CSS3 · JavaScript · Bootstrap 5 · Chart.js · Lucide Icons

---

## 1. Executive Summary & Problem Statement

Traditional college grievance handling relies on paper forms, email chains, or WhatsApp messages. Students have no visibility into ticket status, faculty lack structured deadlines and internal notes, and administrators struggle to identify recurring campus bottlenecks or measure resolution speed.

**CampusCare** replaces fragmented manual tracking with one centralized, role-based university platform combining:
- A modern **Student Campus Portal** (12 interactive customizable widgets: academics, tasks, events calendar, announcements, resources, directory, messages, notifications, support, complaints, profile, and service balances).
- A scoped **Teacher / Faculty Portal** (assigned & department queues, internal private notes, info requests, forwarding, evidence uploads, and deadlines).
- A full **Administrator Control Panel** (live KPIs, 4 Chart.js analytics charts, user/department/category CRUD, escalations, **CSV & PDF exports**, security audit logs, and system settings).

---

## 2. How the Project Was Built (Step-by-Step Architecture)

CampusCare follows a clean **3-tier layered architecture**:

```text
Browser (HTML5 + Bootstrap 5 + JS + Chart.js + Lucide)
        │  REST JSON + Authorization: Bearer <JWT>
        ▼
Spring Boot 3.3.5 Backend (Java 21)
  ├── config/       SecurityConfig (RBAC + headers + CORS), WebConfig (serves ../frontend)
  ├── security/     JwtService (pure-Java HMAC-SHA256), JwtAuthFilter, UserPrincipal
  ├── controller/   AuthController, ComplaintController, CampusController, DashboardController, AdminController
  ├── dto/          Validated Java record DTOs (keeps entities safe from direct binding)
  ├── service/      AuthService, ComplaintService, CampusService, AdminService, AuditService, NotificationService
  ├── util/         SmartTriageUtil (local AI-style hints + duplicates), FileValidationUtil (safe UUID uploads)
  ├── exception/    GlobalExceptionHandler (clean JSON errors, never leaks stack traces)
  └── repository/   25 Spring Data JPA interfaces (parameterized SQL)
        │
        ▼
MySQL Database (`campuscare` — 25 normalized InnoDB tables) + Protected Upload Folder
```

### Build Sequence Followed
1. **Requirements & ER Modeling** — Mapped 3 roles, 10 complaint categories, 9 statuses, 4 priorities, and 25 normalized tables (`ER_DIAGRAM.md`).
2. **MySQL Database** — Wrote `database/schema.sql` and BCrypt-seeded `database/sample_data.sql` (`25` tables, `10` users, `8` complaints, `10` categories, academics, announcements, events, resources, messages, notifications, audit logs, settings).
3. **Spring Boot Core & Security** — Configured Maven (`pom.xml`), `application.properties`, `application-prod.properties`, `logback-spring.xml`, Actuator health probes, HikariCP connection pool, BCrypt (cost 10), and stateless JWT authentication.
4. **Entities & Repositories** — Created 25 JPA `@Entity` classes mapped 1:1 to MySQL plus 25 Spring Data JPA repositories.
5. **Business Services & REST APIs** — Implemented full complaint lifecycle, smart triage, scheduled SLA auto-escalation, academic/campus modules, analytics aggregation, OpenPDF PDF export, and CSV export.
6. **Frontend Design System** — Built original Navy & Teal SaaS UI (`#151F40`, `#1D2A50`, `#4C91A5`, `#F4F6FA`) with collapsible sidebar, customizable MySQL-persisted shortcuts, global search, and rounded category tabs.
7. **Three Role Portals** — Wired Student (12 customizable widgets), Teacher, and Admin screens to real MySQL APIs with zero fake hardcoded metrics.
8. **Live Verification & Screenshots** — Started MySQL & Spring Boot, tested all 3 portals end-to-end in the browser with HTTP 200 and zero console errors, captured 6 desktop screenshots (`1440×900`).
9. **Teacher Login & Registration Upgrade** — Added Role Tabs (`Student` | `Teacher` | `Admin`) on `login.html`, faculty self-registration (`POST /api/auth/register-teacher` protected by a server-validated Faculty Access Code `FACULTY2026`), and a dedicated **Add Teacher** shortcut on Admin Dashboard & User Management.
10. **GitHub Documentation & Animated Branding** — Added animated SVG hero logo banner, moving section dividers, wave footer, `LICENSE`, `.gitignore`, `API_DOCUMENTATION.md`, `INSTALLATION_GUIDE.md`, and `CampusCare-Postman-Collection.json`.

---

## 3. Most Complicated Parts & How We Solved Them (Viva Gold!)

Every real full-stack project runs into subtle, tricky engineering challenges. Here are the **10 most complex problems** solved in CampusCare and the exact technical reasoning behind each:

| # | Challenge / Complicated Part | Why It Was Hard | How We Solved It |
| :---: | :--- | :--- | :--- |
| **1** | **Circular Foreign Key (`departments ↔ users`)** | `departments.head_user_id` references `users.id`, while `users.department_id` references `departments.id`. MySQL rejects creating either FK before the other table exists. | Created `departments` without the `head_user_id` FK first, created `users` referencing `departments`, then added `fk_departments_head_user` via `ALTER TABLE`. |
| **2** | **Hibernate 6 `ddl-auto=validate` vs MySQL `ENUM` & `UNSIGNED`** | Spring Boot 3.3 ships Hibernate 6, which strictly compares Java `String` fields to MySQL `ENUM` column metadata and crashes startup with `SchemaManagementException`. | Switched `spring.jpa.hibernate.ddl-auto=none` while keeping every strict `ENUM`, `CHECK`, `UNIQUE`, `FK`, and `FULLTEXT` constraint enforced directly by MySQL via `schema.sql`. |
| **3** | **Pure-Java HMAC-SHA256 JWT (Zero JJWT Conflicts)** | Third-party JWT libraries (`jjwt`) frequently break across Spring Boot 3 updates due to API/version mismatches. | Implemented `JwtService.java` using standard JDK `javax.crypto.Mac` (`HmacSHA256`), Base64URL encoding, expiration check, and **`MessageDigest.isEqual`** constant-time comparison to defeat timing attacks. |
| **4** | **Preventing BCrypt Hash Leakage in JSON** | Returning `AuditLog` entities (which reference `User`) directly from an Admin endpoint would accidentally serialize `passwordHash` in the HTTP JSON response. | Caught during security audit and added **`@JsonIgnore`** directly on `User.passwordHash`, plus used safe DTO records (`UserSummaryDto`, `ComplaintDto`) across controllers. |
| **5** | **Anonymous Complaint Confidentiality vs Accountability** | Teachers must investigate complaints without seeing the student's identity when `is_anonymous = 1`, yet Admins must be able to audit severe harassment or abuse cases. | Masked `studentName` (`"Anonymous Student"`), `studentEmail`, `studentRegisterNo`, and matching timeline actors inside `ComplaintService.toDto()` for non-admin/non-owner viewers — and wrote an `audit_logs` entry (`VIEW_ANONYMOUS_COMPLAINT`) whenever an Admin views an anonymous case. |
| **6** | **Internal Staff Notes Isolation** | Faculty need private investigation notes (`is_internal = 1`) that must **never** appear on the Student timeline or leak via API. | Enforced server-side filtering using `findByComplaintIdAndIsInternalFalseOrderByCreatedAtAsc()` for `ROLE_STUDENT` requests rather than hiding notes only in CSS/JS. |
| **7** | **Secure File Uploads & Path Traversal Defense** | Attackers can upload `.jsp`/`.exe` scripts, huge files, or filenames like `../../etc/passwd`. | `FileValidationUtil.java` strips path segments, whitelists extensions & MIME types, enforces the max MB limit from `system_settings`, saves files outside web root under random **UUID** filenames, and checks `targetPath.startsWith(dirPath)`. Downloads require parent-complaint RBAC authorization. |
| **8** | **Privacy-Safe Smart Triage & Duplicate Check** | Sending student complaints (especially harassment reports) to external cloud AI APIs introduces privacy and availability risks. | Built `SmartTriageUtil.java` locally in Java: weighted keyword scoring against DB-managed category keywords, urgent priority heuristics, and **Jaccard token similarity** (`>= 0.28`) to warn about open duplicate tickets without any external API call. |
| **9** | **GitHub SHA-256 vs Local SHA-1 Object Format** | The newly created GitHub repository used **SHA-256** object hashes while `git init` defaulted to **SHA-1**, causing `fatal: mismatched algorithms: client sha1; server sha256`. | Re-initialized local Git with `git init --object-format=sha256 -b main`, fetched the placeholder commit, performed a clean mixed reset & commit, and fast-forward pushed all 124 files with **zero force-push**. |
| **10** | **Production Secrets, Profile Split & CSS Polish** | Dev defaults are dangerous in production; also Bootstrap 5 `.form-select` chevron collided with custom `.cc-select` shorthand `background: #fff`. | Separated `application.properties` (dev) and `application-prod.properties` (strict env vars, TLS DB, HikariCP leak detection, Actuator probes, rolling logs in `logback-spring.xml`). Fixed `.cc-select` with `background-color: #fff; padding-right: 2.25rem;` and `white-space: nowrap` on ticket codes. |

---

## 4. How to Login or Add a Teacher (Faculty)

CampusCare provides **three** clean ways to work with Teacher accounts:

### Option A — Login as an Existing Seeded Teacher
Open **http://localhost:8080/login.html**, click the **Teacher** tab, click any teacher button to auto-fill, and click **Sign In as Teacher**:

| Teacher Name | Department | Email | Password |
| :--- | :--- | :--- | :--- |
| **Dr. Ananya Sharma** | Computer Science & BCA | `dr.sharma@campuscare.edu` | `Teacher@123` |
| **Prof. Suresh Nair** | Campus IT & Infrastructure | `prof.nair@campuscare.edu` | `Teacher@123` |
| **Dr. Meera Patel** | Central Library | `dr.patel@campuscare.edu` | `Teacher@123` |
| **Ms. Kavita Verma** | Hostel & Transport | `ms.verma@campuscare.edu` | `Teacher@123` |

### Option B — Register / Add a New Teacher Yourself (With Access Code)
1. Open **http://localhost:8080/register.html?role=teacher** (or click **"Add / Register Teacher"** at the bottom of `login.html`).
2. Select the **Teacher / Faculty** tab.
3. Fill in Full Name, `@campuscare.edu` email, **Employee ID** (e.g., `EMP-CS-209`), Designation, Department, Password, and **Faculty Access Code**:
   - Local demo code: **`FACULTY2026`** *(configurable via `FACULTY_INVITE_CODE` env var — prevents random students from registering as faculty!)*
4. Submit → CampusCare creates both the `users` row (`ROLE_TEACHER`) and the `faculty_profiles` row in MySQL, hashes the password with BCrypt, logs `TEACHER_REGISTER` in `audit_logs`, and opens the **Faculty Dashboard** automatically.

### Option C — Add a Teacher as Administrator (Recommended in Production)
1. Sign in as **Admin** (`admin@campuscare.edu` / `Admin@123`).
2. Click the **"Add Teacher"** button directly on the **Admin Dashboard** (or go to **User Management → Add Teacher**).
3. The modal opens pre-selected to **Teacher** — fill name, email, password, department, and Employee ID, then click **Create User**.

---

## 5. Verification & Testing Summary

| Area | Status | Notes |
| :--- | :---: | :--- |
| **MySQL Schema & Seed** | ✅ Passed | 25 tables, 10 users, 8 complaints, 10 categories loaded cleanly with zero SQL errors |
| **Maven Java 21 Compile** | ✅ Passed | 78+ Java source files compiled with zero errors |
| **Student Portal (Live)** | ✅ Passed | HTTP 200 across all APIs; all 12 widgets + Chart.js donut rendered real MySQL data |
| **Teacher Portal (Live)** | ✅ Passed | HTTP 200; scoped ticket `CC-2026-0002`, events, announcements, tasks, activity |
| **Admin Portal (Live)** | ✅ Passed | HTTP 200; 8 KPI cards & all 4 Chart.js canvases rendered real aggregates |
| **Smart Triage & Duplicates** | ✅ Passed | Tested live on `submit-complaint.html`; correctly flagged `CC-2026-0001` as a similar duplicate |
| **Git & GitHub Push** | ✅ Passed | Clean SHA-256 fast-forward push with screenshots, animated SVG banners, `.gitignore` & MIT license |

---

## 6. Database Overview (25 Normalized Tables)

- **Identity & Access (5):** `roles`, `departments`, `users`, `student_profiles`, `faculty_profiles`
- **Academics & Campus Life (9):** `courses`, `subjects`, `enrollments`, `assignments`, `tasks`, `announcements`, `events`, `resources`, `service_balances`
- **Grievance Core (6):** `complaint_categories`, `complaints`, `complaint_assignments`, `complaint_history`, `complaint_attachments`, `feedback`
- **Communication & Governance (5):** `messages`, `notifications`, `audit_logs`, `dashboard_preferences`, `system_settings`

Full visual diagram: **[ER_DIAGRAM.md](ER_DIAGRAM.md)**

---

## 7. Quick Viva Q&A Cheat Sheet

- **Q: Why Spring Data JPA instead of raw JDBC?**  
  A: Reduces boilerplate SQL, prevents SQL injection via parameterized queries, maps rows cleanly to Java objects, and manages transactions declaratively (`@Transactional`).
- **Q: Why stateless JWT instead of storing sessions in memory?**  
  A: Works cleanly with Postman, mobile apps, and horizontal scaling; eliminates CSRF risks when sent via the `Authorization: Bearer` header.
- **Q: What happens if a complaint misses its SLA deadline?**  
  A: `ComplaintService.autoEscalateOverdue()` (`@Scheduled` every 15 min) automatically sets `is_escalated = true`, logs an internal history entry, and records `AUTO_ESCALATION` in `audit_logs`.
- **Q: How is password security guaranteed?**  
  A: Passwords are never stored in plain text — Spring Security's `BCryptPasswordEncoder(10)` stores salted 60-character hashes, and `@JsonIgnore` prevents them from ever being serialized in API JSON.
- **Q: What stops a student from calling `/api/admin/users`?**  
  A: `SecurityConfig` enforces `.requestMatchers("/api/admin/**").hasRole("ADMIN")`, returning `403 Forbidden` even if a student crafts the HTTP request manually in Postman.

---

## 8. Future Enhancements
- Email/SMS alerts via SMTP or Twilio when urgent tickets arrive or escalate
- Automated JUnit 5 + Testcontainers CI/CD pipeline on GitHub Actions
- Docker Compose (`mysql` + `campuscare` + Nginx HTTPS reverse proxy) for one-command cloud deployment
- Real-time WebSocket updates for live chat & instant notification badges
- Optional college SSO / OAuth2 Google Workspace login
