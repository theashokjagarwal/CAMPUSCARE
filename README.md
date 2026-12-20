<div align="center">

  <img src="frontend/assets/logo.svg" alt="CampusCare Logo" width="76" height="76" />

  # CampusCare
  ### Smart Campus Portal & Grievance Management System

  **Your Voice, Our Priority.**

  A full-stack, role-based university portal that unifies student academics, campus announcements, events, tasks, resources, directory, messaging, and end-to-end grievance management into one secure **Java Spring Boot + MySQL** platform.

  <p>
    <img src="https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21" />
    <img src="https://img.shields.io/badge/Spring_Boot-3.3.5-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot" />
    <img src="https://img.shields.io/badge/Spring_Security-JWT_%2B_BCrypt-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white" alt="Spring Security" />
    <img src="https://img.shields.io/badge/MySQL-25_Tables-4479A1?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL" />
    <img src="https://img.shields.io/badge/Bootstrap-5.3-7952B3?style=for-the-badge&logo=bootstrap&logoColor=white" alt="Bootstrap 5" />
    <img src="https://img.shields.io/badge/Chart.js-4.4-FF6384?style=for-the-badge&logo=chartdotjs&logoColor=white" alt="Chart.js" />
    <img src="https://img.shields.io/badge/License-MIT-4C91A5?style=for-the-badge" alt="MIT License" />
  </p>

  <p>
    <a href="#-screenshots">Screenshots</a> •
    <a href="#-features">Features</a> •
    <a href="#-architecture">Architecture</a> •
    <a href="#-quick-start">Quick Start</a> •
    <a href="#-demo-accounts">Demo Accounts</a> •
    <a href="#-api-documentation">API Docs</a>
  </p>

</div>

---

## 📸 Screenshots

### Landing Page & Secure Login
<table>
  <tr>
    <td width="50%" align="center">
      <img src="screenshots/landing-page.png" alt="CampusCare Landing Page" />
      <br /><sub><b>Public Landing Page</b> — Modern navy & teal university portal identity</sub>
    </td>
    <td width="50%" align="center">
      <img src="screenshots/login-page.png" alt="CampusCare Login Page" />
      <br /><sub><b>Role-Based Sign In</b> — Auto-routes Students, Teachers & Admins via JWT</sub>
    </td>
  </tr>
</table>

### Student Portal (12 Interactive Widgets & Smart Complaint Filing)
<table>
  <tr>
    <td width="50%" align="center">
      <img src="screenshots/student-dashboard.png" alt="Student Dashboard" />
      <br /><sub><b>Student Dashboard</b> — 12 customizable widgets, category tabs & live Chart.js</sub>
    </td>
    <td width="50%" align="center">
      <img src="screenshots/submit-complaint.png" alt="Submit Complaint with Smart Triage" />
      <br /><sub><b>Smart Complaint Filing</b> — Local category/priority hints & duplicate detection</sub>
    </td>
  </tr>
</table>

### Teacher & Administrator Portals
<table>
  <tr>
    <td width="50%" align="center">
      <img src="screenshots/teacher-dashboard.png" alt="Teacher Dashboard" />
      <br /><sub><b>Faculty Dashboard</b> — Scoped assignments, deadlines, events & tasks</sub>
    </td>
    <td width="50%" align="center">
      <img src="screenshots/admin-dashboard.png" alt="Admin Dashboard" />
      <br /><sub><b>Administrator Control Panel</b> — Live KPIs, 4 Chart.js analytics & SLA tracking</sub>
    </td>
  </tr>
</table>

---

## ✨ Features

### 🎓 Student Portal (`ROLE_STUDENT`)
- **12 Customizable Dashboard Widgets** (reorder/show/hide persisted directly in MySQL):
  1. Academic Overview (register no., course, semester, attendance %, subjects, grad year)
  2. My Academics (enrolled subjects, credits, faculty, progress bars, assignments)
  3. My Tasks (personal & coursework reminders with full CRUD)
  4. Events & Calendar (monthly view for exams, deadlines, workshops, holidays, clubs)
  5. Announcements (searchable & filterable campus notices)
  6. Resources (study materials, notes, PDFs & links)
  7. Campus Directory (searchable faculty & staff contact cards)
  8. Messages & Notifications (live unread badges)
  9. Campus Support (department help desk & FAQs)
  10. My Complaints (live counts + Chart.js status donut)
  11. Academic Profile (completion meter & details)
  12. Student Services & Balances (optional college-configured dues)
- **Full Grievance Workflow:** 10 categories, 4 priorities, 9 statuses (`SUBMITTED`, `ASSIGNED`, `UNDER_REVIEW`, `IN_PROGRESS`, `AWAITING_STUDENT_RESPONSE`, `RESOLVED`, `CLOSED`, `REOPENED`, `REJECTED`), file attachments, anonymous reporting with confidentiality safeguards, visual status timeline, reply to info requests, reopen with reason, and 5-star feedback.
- **Privacy-Safe Smart Triage:** Local keyword-based category suggestion, priority recommendation, and Jaccard duplicate detection — zero confidential student data leaves your server.

### 👩‍🏫 Teacher / Faculty Portal (`ROLE_TEACHER`)
- Scoped **Assigned** and **Department** complaint queues
- **Student Requests** and **Resolution History** tabs
- Post public updates, **private internal notes** (hidden from students), request additional info, upload supporting documents, and forward complaints to authorized departments
- Integrated tasks, calendar, announcements, resources, directory, and messaging

### 🛡️ Administrator Control Panel (`ROLE_ADMIN`)
- Live system KPIs: Students, Teachers, Departments, Total/Pending/In-Progress/Resolved/Overdue Complaints
- **4 Live Chart.js Visualizations:** Category distribution, priority breakdown, monthly trends, and department performance
- **User Management:** Add/edit students, teachers & admins, assign roles, activate/deactivate accounts
- **Complaint Console:** Search/filter, assign department & teacher, override priority, manually escalate overdue cases, audit-logged anonymous complaint access
- **Campus Management:** Departments, categories & SLA defaults, announcements, events, resources, service balances
- **Real Exports:** Download **CSV** and formatted **PDF** reports (powered by OpenPDF)
- **Governance:** Security audit log viewer & MySQL-backed system settings

### 🔒 Security Highlights
- **BCrypt** (cost 10) password hashing with `@JsonIgnore` on `passwordHash`
- **Stateless HMAC-SHA256 JWT** authentication with role-based access control (`@EnableMethodSecurity`)
- **SQL Injection Defense:** Parameterized Spring Data JPA / Hibernate queries
- **XSS Defense:** Strict output escaping (`CCUI.escapeHtml`) across all rendered UI views
- **Secure File Uploads:** Extension/MIME/size validation, UUID filenames, path-traversal protection stored outside web root
- **Scheduled SLA Auto-Escalation:** Background task flags overdue complaints automatically
- **Anonymous Protection:** Masks student identity from unauthorized viewers while logging authorized admin access in `audit_logs`

---

## 🏗️ Architecture

```mermaid
flowchart LR
    subgraph Client["Frontend (HTML5 / Bootstrap 5 / Chart.js / Lucide)"]
        S["Student Portal"]
        T["Teacher Portal"]
        A["Admin Portal"]
    end

    subgraph Backend["Spring Boot 3.3.5 (Java 21)"]
        SEC["security/\n(JWT + BCrypt + RBAC)"]
        CTRL["controller/\n(REST APIs)"]
        SVC["service/\n(Business Logic & SLA)"]
        UTIL["util/\n(Smart Triage & File Safety)"]
        REPO["repository/\n(Spring Data JPA)"]
    end

    subgraph Storage["Persistence"]
        DB[("MySQL: campuscare\n(25 Normalized Tables)")]
        FS["Protected Upload Store"]
    end

    Client -->|"REST JSON + Bearer JWT"| SEC
    SEC --> CTRL
    CTRL --> SVC
    SVC --> UTIL
    SVC --> REPO
    REPO --> DB
    SVC --> FS
```

---

## 🗄️ Database Schema

CampusCare uses **25 normalized MySQL tables** (23 core + 2 supporting):
`roles`, `departments`, `users`, `courses`, `student_profiles`, `faculty_profiles`, `subjects`, `enrollments`, `assignments`, `tasks`, `announcements`, `events`, `resources`, `service_balances`, `complaint_categories`, `complaints`, `complaint_assignments`, `complaint_history`, `complaint_attachments`, `feedback`, `messages`, `notifications`, `audit_logs`, `dashboard_preferences`, `system_settings`.

👉 See **[ER_DIAGRAM.md](ER_DIAGRAM.md)** for the full visual ER diagram and table relationship guide.

---

## 🚀 Quick Start

### Prerequisites
- **Java 21** (OpenJDK)
- **Apache Maven 3.8+**
- **MySQL 8.0+** (or MySQL Workbench)

### 1. Clone the Repository
```bash
git clone https://github.com/theashokjagarwal/CAMPUSCARE.git
cd CampusCare
```

### 2. Create & Seed the MySQL Database
```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/sample_data.sql
```
*(Or execute both scripts in **MySQL Workbench** — `schema.sql` first, then `sample_data.sql`.)*

### 3. Configure Environment & Run Spring Boot
```bash
export DB_USERNAME=root
export DB_PASSWORD=your_mysql_password   # Leave empty if root has no password locally
export JWT_SECRET=replace-with-a-strong-secret-at-least-32-characters

cd backend
mvn spring-boot:run
```

### 4. Open CampusCare
Visit **http://localhost:8080/** — Spring Boot serves both the REST APIs and the complete frontend seamlessly!

For detailed setup & troubleshooting, see **[INSTALLATION_GUIDE.md](INSTALLATION_GUIDE.md)**.

---

## 🔑 Demo Accounts

| Role | Email | Password | Dashboard |
|---|---|---|---|
| **Student** | `aarav.mehta@campuscare.edu` | `Student@123` | `/student/dashboard.html` |
| **Teacher** | `dr.sharma@campuscare.edu` | `Teacher@123` | `/teacher/dashboard.html` |
| **Admin** | `admin@campuscare.edu` | `Admin@123` | `/admin/dashboard.html` |

*(Change or remove demo accounts before any production deployment.)*

---

## 📡 API Documentation

- Full endpoint reference: **[API_DOCUMENTATION.md](API_DOCUMENTATION.md)**
- Postman collection: **[CampusCare-Postman-Collection.json](CampusCare-Postman-Collection.json)**

---

## 📂 Project Structure

```text
CampusCare/
├── backend/                     # Java 21 + Spring Boot 3.3.5 REST API
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/campuscare/
│       │   ├── config/          # SecurityConfig, WebConfig
│       │   ├── controller/      # 5 REST controllers
│       │   ├── dto/             # Validated request/response DTO records
│       │   ├── entity/          # 25 JPA entities matching MySQL 1:1
│       │   ├── exception/       # Global JSON error handling
│       │   ├── repository/      # 25 Spring Data JPA repositories
│       │   ├── security/        # Pure-Java HMAC JWT + UserDetailsService
│       │   ├── service/         # Auth, Complaint, Campus, Admin, Audit, Notification
│       │   └── util/            # SmartTriageUtil, FileValidationUtil
│       └── resources/
│           └── application.properties
├── frontend/                    # Responsive Navy & Teal UI (Bootstrap 5, Chart.js, Lucide)
│   ├── index.html               # Landing page
│   ├── login.html               # Shared login
│   ├── register.html            # Student registration
│   ├── assets/logo.svg          # CampusCare logo
│   ├── components/              # Reusable sidebar/topbar/search & campus page modules
│   ├── css/                     # Design system & widget styles
│   ├── js/                      # config.js, api.js, ui.js
│   ├── student/                 # 12-widget dashboard, complaints, timeline, campus hub
│   ├── teacher/                 # Faculty dashboard, assigned/dept queues, details
│   └── admin/                   # Analytics, users, complaints, reports (CSV/PDF), audits
├── database/
│   ├── schema.sql               # 25-table normalized MySQL schema
│   └── sample_data.sql          # Realistic BCrypt-seeded dataset
├── documentation/
│   └── database_design.md       # Beginner-friendly DB normalization guide
├── screenshots/                 # Desktop portal screenshots
├── API_DOCUMENTATION.md
├── ER_DIAGRAM.md
├── INSTALLATION_GUIDE.md
├── CampusCare-Postman-Collection.json
└── LICENSE
```

---

## 📄 License

This project is licensed under the [MIT License](LICENSE). Built as a **BCA Final-Year Full-Stack Java Project**.
