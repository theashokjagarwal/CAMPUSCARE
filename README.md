<div align="center">

  <!-- Animated Graphical Moving Logo & Hero Banner -->
  <a href="https://github.com/theashokjagarwal/CAMPUSCARE">
    <img src="screenshots/campuscare-hero-banner.svg" alt="CampusCare Animated Logo & Banner" width="100%" />
  </a>

  <br />

  <p>
    <img src="https://img.shields.io/badge/Java-21_LTS-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21" />
    <img src="https://img.shields.io/badge/Spring_Boot-3.3.5-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot" />
    <img src="https://img.shields.io/badge/Spring_Security-JWT_%2B_BCrypt-151F40?style=for-the-badge&logo=springsecurity&logoColor=white" alt="Spring Security" />
    <img src="https://img.shields.io/badge/MySQL-25_Tables-4479A1?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL" />
    <img src="https://img.shields.io/badge/Bootstrap-5.3-7952B3?style=for-the-badge&logo=bootstrap&logoColor=white" alt="Bootstrap 5" />
    <img src="https://img.shields.io/badge/Chart.js-4.4-4C91A5?style=for-the-badge&logo=chartdotjs&logoColor=white" alt="Chart.js" />
    <img src="https://img.shields.io/badge/License-MIT-059669?style=for-the-badge" alt="MIT License" />
  </p>

  <p>
    <b>
      <a href="#-live-preview">Preview</a> &nbsp;·&nbsp;
      <a href="#-three-role-portals">Portals</a> &nbsp;·&nbsp;
      <a href="#-system-architecture">Architecture</a> &nbsp;·&nbsp;
      <a href="#-quick-start">Quick Start</a> &nbsp;·&nbsp;
      <a href="#-demo-accounts">Demo Accounts</a> &nbsp;·&nbsp;
      <a href="#-documentation">Docs</a>
    </b>
  </p>

  <sub>A modern, full-stack university campus portal &amp; grievance management platform built for real-world deployment and BCA final-year demonstration.</sub>

</div>

<br />

<img src="screenshots/section-divider.svg" alt="" width="100%" />

## ✨ At a Glance

| Metric | Details |
| :---: | :--- |
| **3 Portals** | Dedicated **Student**, **Teacher / Faculty**, and **Administrator** dashboards sharing one secure backend |
| **25 Tables** | Fully normalized MySQL InnoDB schema with foreign keys, constraints, indexes & `FULLTEXT` search |
| **12 Widgets** | Customizable Student dashboard with reorder & hide preferences persisted in MySQL |
| **9 Statuses** | Trackable grievance lifecycle from `SUBMITTED` through `AWAITING_STUDENT_RESPONSE`, `RESOLVED`, `CLOSED` & `REOPENED` |
| **Privacy First** | BCrypt hashing, stateless HMAC-SHA256 JWT, UUID file uploads, anonymous masking & local smart triage |

<img src="screenshots/section-divider.svg" alt="" width="100%" />

## 📸 Live Preview

### Public Experience
<table>
  <tr>
    <td width="50%" align="center">
      <img src="screenshots/landing-page.png" alt="CampusCare Landing Page" />
      <br /><sub><b>🏠 Landing Page</b> — Navy &amp; teal SaaS branding, modules &amp; security overview</sub>
    </td>
    <td width="50%" align="center">
      <img src="screenshots/login-page.png" alt="CampusCare Login Page" />
      <br /><sub><b>🔐 Role-Based Login</b> — Split-screen auth that routes automatically by role</sub>
    </td>
  </tr>
</table>

### Student Experience
<table>
  <tr>
    <td width="50%" align="center">
      <img src="screenshots/student-dashboard.png" alt="Student Dashboard" />
      <br /><sub><b>🎓 Student Dashboard</b> — 12 customizable widgets, category tabs &amp; live Chart.js</sub>
    </td>
    <td width="50%" align="center">
      <img src="screenshots/submit-complaint.png" alt="Submit Complaint with Smart Triage" />
      <br /><sub><b>✨ Smart Complaint Filing</b> — Local category/priority hints &amp; duplicate alerts</sub>
    </td>
  </tr>
</table>

### Faculty & Administrator Experience
<table>
  <tr>
    <td width="50%" align="center">
      <img src="screenshots/teacher-dashboard.png" alt="Teacher Dashboard" />
      <br /><sub><b>👩‍🏫 Faculty Portal</b> — Scoped assignments, deadlines, events &amp; tasks</sub>
    </td>
    <td width="50%" align="center">
      <img src="screenshots/admin-dashboard.png" alt="Admin Dashboard" />
      <br /><sub><b>🛡️ Admin Control Panel</b> — 8 live KPIs, 4 Chart.js analytics &amp; Add Teacher shortcut</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" align="center">
      <img src="screenshots/register-teacher.png" alt="Teacher Registration" />
      <br /><sub><b>📝 Teacher / Faculty Registration</b> — Employee ID, designation &amp; access code check</sub>
    </td>
    <td width="50%" align="center">
      <img src="screenshots/admin-users-add-teacher.png" alt="Admin Add Teacher Modal" />
      <br /><sub><b>➕ Admin Add Teacher</b> — User Management modal pre-selected to Teacher</sub>
    </td>
  </tr>
</table>

<img src="screenshots/section-divider.svg" alt="" width="100%" />

## 🎯 Three Role Portals

<table>
  <tr>
    <td width="33%" valign="top">
      <h3>🎓 Student</h3>
      <ul>
        <li><b>12 Customizable Widgets</b> (saved in MySQL)</li>
        <li>Academics, subjects, attendance &amp; assignments</li>
        <li>Tasks CRUD &amp; monthly Events calendar</li>
        <li>Announcements, resources &amp; directory</li>
        <li>Messages, notifications &amp; service balances</li>
        <li>Anonymous complaints, file uploads &amp; timeline</li>
        <li>Reply, reopen with reason &amp; 5-star feedback</li>
      </ul>
    </td>
    <td width="33%" valign="top">
      <h3>👩‍🏫 Faculty</h3>
      <ul>
        <li>Scoped <b>Assigned</b> &amp; <b>Department</b> queues</li>
        <li><b>Student Requests</b> &amp; <b>Resolution History</b></li>
        <li>Status updates &amp; info requests</li>
        <li><b>Private internal notes</b> (hidden from students)</li>
        <li>Upload supporting evidence files</li>
        <li>Forward complaints to authorized depts</li>
        <li>Integrated tasks, calendar &amp; notices</li>
      </ul>
    </td>
    <td width="33%" valign="top">
      <h3>🛡️ Administrator</h3>
      <ul>
        <li><b>8 Live KPIs</b> &amp; <b>4 Chart.js charts</b></li>
        <li>Student, teacher &amp; role CRUD management</li>
        <li>Assign departments/teachers &amp; override priority</li>
        <li>Manual &amp; scheduled SLA auto-escalation</li>
        <li>Manage departments, categories &amp; SLAs</li>
        <li>Publish notices, events, resources &amp; balances</li>
        <li><b>CSV &amp; PDF exports</b>, audit logs &amp; settings</li>
      </ul>
    </td>
  </tr>
</table>

<img src="screenshots/section-divider.svg" alt="" width="100%" />

## 🏗️ System Architecture

```mermaid
flowchart LR
    subgraph Client["Frontend  ·  HTML5 / Bootstrap 5 / Chart.js / Lucide"]
        S["🎓 Student Portal"]
        T["👩‍🏫 Faculty Portal"]
        A["🛡️ Admin Console"]
    end

    subgraph Backend["Backend  ·  Java 21 + Spring Boot 3.3.5"]
        SEC["security/\nJWT + BCrypt + RBAC"]
        CTRL["controller/\n5 REST Controllers"]
        SVC["service/\nBusiness Logic & SLA"]
        UTIL["util/\nSmart Triage & File Safety"]
        REPO["repository/\n25 JPA Repositories"]
    end

    subgraph Storage["Persistence"]
        DB[("MySQL: campuscare\n25 Normalized Tables")]
        FS["Protected Uploads\n(UUID Filenames)"]
    end

    Client -->|"REST JSON + Bearer JWT"| SEC
    SEC --> CTRL --> SVC --> REPO --> DB
    SVC --> UTIL
    SVC --> FS
```

### 🔄 Grievance Resolution Lifecycle

```mermaid
flowchart LR
    Sub["SUBMITTED"] --> Asg["ASSIGNED"]
    Asg --> Rev["UNDER REVIEW"]
    Rev --> Prog["IN PROGRESS"]
    Prog --> Wait["AWAITING STUDENT RESPONSE"]
    Wait --> Prog
    Prog --> Res["RESOLVED"]
    Res --> Cls["CLOSED"]
    Res --> Reo["REOPENED"]
    Reo --> Prog
    Rev --> Rej["REJECTED"]
```

<img src="screenshots/section-divider.svg" alt="" width="100%" />

## 🚀 Quick Start

### 1. Clone the Repository
```bash
git clone https://github.com/theashokjagarwal/CAMPUSCARE.git
cd CAMPUSCARE
```

### 2. Import the MySQL Database
```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/sample_data.sql
```
> <sub>Prefer a GUI? Open both scripts in **MySQL Workbench** and click ⚡ Execute — `schema.sql` first, then `sample_data.sql`.</sub>

### 3. Set Environment Variables & Run Spring Boot
```bash
export DB_USERNAME=root
export DB_PASSWORD=your_mysql_password   # leave blank if local root has no password
export JWT_SECRET=replace-with-a-strong-secret-at-least-32-characters

cd backend
mvn spring-boot:run
```

### 4. Open in Your Browser
Visit **http://localhost:8080/** — Spring Boot serves **both** the REST APIs and the complete frontend on the same origin!

<img src="screenshots/section-divider.svg" alt="" width="100%" />

## 🔑 Demo Accounts

| Role | Email | Password | Portal Route |
| :--- | :--- | :--- | :--- |
| 🎓 **Student** | `aarav.mehta@campuscare.edu` | `Student@123` | `/student/dashboard.html` |
| 👩‍🏫 **Teacher** | `dr.sharma@campuscare.edu` | `Teacher@123` | `/teacher/dashboard.html` |
| 🛡️ **Admin** | `admin@campuscare.edu` | `Admin@123` | `/admin/dashboard.html` |

> <sub>All passwords are stored as cost-10 **BCrypt** hashes in MySQL (`@JsonIgnore` prevents them from ever leaving the backend). Change or remove seeded accounts before any production deployment.</sub>

<img src="screenshots/section-divider.svg" alt="" width="100%" />

## 🔒 Security & Smart Features

- **BCrypt + Stateless HMAC-SHA256 JWT** with role-based endpoint guards (`@EnableMethodSecurity`)
- **SQL Injection & XSS Protection** via parameterized JPA queries and strict DOM escaping (`CCUI.escapeHtml`)
- **Safe File Uploads** validated by extension, MIME type, size limit, UUID renaming & path-traversal checks
- **Privacy-Safe Smart Triage** runs 100% locally in Java (`SmartTriageUtil.java`) — category hints, priority recommendations & Jaccard duplicate detection with zero external AI calls
- **Scheduled Auto-Escalation** flags SLA-overdue complaints automatically and logs events in `audit_logs`

<details>
<summary><b>🗄️ View All 25 Database Tables</b></summary>

<br />

- **Identity & Access:** `roles`, `departments`, `users`, `student_profiles`, `faculty_profiles`
- **Academics & Campus:** `courses`, `subjects`, `enrollments`, `assignments`, `tasks`, `announcements`, `events`, `resources`, `service_balances`
- **Grievance Core:** `complaint_categories`, `complaints`, `complaint_assignments`, `complaint_history`, `complaint_attachments`, `feedback`
- **Comms & Governance:** `messages`, `notifications`, `audit_logs`, `dashboard_preferences`, `system_settings`

Full diagram & relationships: **[ER_DIAGRAM.md](ER_DIAGRAM.md)**
</details>

<details>
<summary><b>📂 View Complete Project Structure</b></summary>

<br />

```text
CAMPUSCARE/
├── backend/                     # Java 21 + Spring Boot 3.3.5 REST API
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/campuscare/
│       │   ├── config/          # SecurityConfig, WebConfig
│       │   ├── controller/      # 5 REST controllers
│       │   ├── dto/             # Validated DTO records
│       │   ├── entity/          # 25 JPA entities (1:1 with MySQL)
│       │   ├── exception/       # Global JSON error handler
│       │   ├── repository/      # 25 Spring Data JPA repositories
│       │   ├── security/        # Pure-Java HMAC JWT + RBAC filter
│       │   ├── service/         # Auth, Complaint, Campus, Admin, Audit, Notify
│       │   └── util/            # SmartTriageUtil, FileValidationUtil
│       └── resources/
│           └── application.properties
├── frontend/                    # Navy & Teal SaaS UI (Bootstrap 5, Chart.js, Lucide)
│   ├── index.html · login.html · register.html
│   ├── assets/logo.svg
│   ├── components/              # app-shell.js, campus-pages.js
│   ├── css/                     # campuscare.css, widgets.css
│   ├── js/                      # config.js, api.js, ui.js
│   ├── student/ · teacher/ · admin/
├── database/
│   ├── schema.sql               # 25-table normalized MySQL schema
│   └── sample_data.sql          # Realistic BCrypt-seeded sample dataset
├── documentation/
│   └── database_design.md
├── screenshots/                 # Animated SVG banners + 6 desktop screenshots
├── API_DOCUMENTATION.md · ER_DIAGRAM.md · INSTALLATION_GUIDE.md
├── CampusCare-Postman-Collection.json
└── LICENSE
```
</details>

<details>
<summary><b>🧰 Full Technology Stack</b></summary>

<br />

| Layer | Technologies |
| :--- | :--- |
| **Frontend** | HTML5, CSS3, JavaScript (ES6+), Bootstrap 5.3, Chart.js 4.4, Lucide Icons, Inter Font |
| **Backend** | Java 21, Spring Boot 3.3.5, Spring Web, Spring Data JPA, Hibernate, Bean Validation |
| **Security** | Spring Security 6, BCrypt (cost 10), Stateless HMAC-SHA256 JWT, RBAC |
| **Reports** | CSV export & formatted PDF generation via OpenPDF 2.0.3 |
| **Database** | MySQL 8+/9+/26+ (InnoDB, `utf8mb4`), MySQL Workbench |
| **Tooling** | Maven, Git, GitHub, Postman, IntelliJ IDEA |
</details>

<img src="screenshots/section-divider.svg" alt="" width="100%" />

## 📚 Documentation

| Document | Purpose |
| :--- | :--- |
| **[PROJECT_REPORT.md](PROJECT_REPORT.md)** | Full project reference report, tricky challenges solved & viva Q&amp;A |
| **[INSTALLATION_GUIDE.md](INSTALLATION_GUIDE.md)** | Step-by-step local setup & beginner troubleshooting |
| **[ER_DIAGRAM.md](ER_DIAGRAM.md)** | Full Mermaid ER diagram & table-by-table relationships |
| **[API_DOCUMENTATION.md](API_DOCUMENTATION.md)** | Complete REST endpoint reference by role |
| **[database_design.md](documentation/database_design.md)** | Plain-English database normalization guide |
| **[CampusCare-Postman-Collection.json](CampusCare-Postman-Collection.json)** | Ready-to-import Postman API test collection |
| **[LICENSE](LICENSE)** | MIT License |

<br />

<div align="center">
  <img src="screenshots/campuscare-footer.svg" alt="CampusCare Animated Footer" width="100%" />
</div>
