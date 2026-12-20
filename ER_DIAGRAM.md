# CampusCare — Database ER Diagram & Table Relationships

**Database Name:** `campuscare`  
**Engine:** MySQL InnoDB · `utf8mb4`  
**Total Tables:** 23 required core tables + 2 supporting tables (`dashboard_preferences`, `system_settings`)

---

## Entity-Relationship Diagram

```mermaid
erDiagram
    ROLES ||--o{ USERS : "defines role"
    DEPARTMENTS ||--o{ USERS : "groups"
    USERS ||--o| STUDENT_PROFILES : "student details"
    USERS ||--o| FACULTY_PROFILES : "faculty details"

    DEPARTMENTS ||--o{ COURSES : "offers"
    COURSES ||--o{ STUDENT_PROFILES : "enrolled course"
    COURSES ||--o{ SUBJECTS : "contains"
    FACULTY_PROFILES ||--o{ SUBJECTS : "teaches"

    STUDENT_PROFILES ||--o{ ENROLLMENTS : "takes"
    SUBJECTS ||--o{ ENROLLMENTS : "has students"
    SUBJECTS ||--o{ ASSIGNMENTS : "has coursework"
    SUBJECTS ||--o{ RESOURCES : "shares files"
    USERS ||--o{ RESOURCES : "uploads"

    DEPARTMENTS ||--o{ ANNOUNCEMENTS : "publishes for"
    USERS ||--o{ ANNOUNCEMENTS : "creates"
    DEPARTMENTS ||--o{ EVENTS : "organizes"
    USERS ||--o{ EVENTS : "creates"
    USERS ||--o{ TASKS : "manages"

    USERS ||--o{ MESSAGES : "sends"
    USERS ||--o{ MESSAGES : "receives"
    USERS ||--o{ NOTIFICATIONS : "receives"

    COMPLAINT_CATEGORIES ||--o{ COMPLAINTS : "classifies"
    DEPARTMENTS ||--o{ COMPLAINTS : "target dept"
    USERS ||--o{ COMPLAINTS : "submits"
    COMPLAINTS ||--o{ COMPLAINT_ASSIGNMENTS : "assigned via"
    DEPARTMENTS ||--o{ COMPLAINT_ASSIGNMENTS : "assigned dept"
    USERS ||--o{ COMPLAINT_ASSIGNMENTS : "assigned teacher"
    USERS ||--o{ COMPLAINT_ASSIGNMENTS : "assigned by admin"
    COMPLAINTS ||--o{ COMPLAINT_HISTORY : "tracks changes"
    USERS ||--o{ COMPLAINT_HISTORY : "changed by"
    COMPLAINTS ||--o{ COMPLAINT_ATTACHMENTS : "has evidence"
    USERS ||--o{ COMPLAINT_ATTACHMENTS : "uploaded by"
    COMPLAINTS ||--o| FEEDBACK : "receives rating"
    USERS ||--o{ FEEDBACK : "submitted by"

    USERS ||--o{ SERVICE_BALANCES : "charged to"
    USERS ||--o{ AUDIT_LOGS : "performed by"
    USERS ||--o{ DASHBOARD_PREFERENCES : "customizes"
```

---

## Complete Table Relationship Reference

### A. Identity & Access Management
| # | Table | Primary Key | Foreign Keys / Relationships | Purpose |
|---|---|---|---|---|
| 1 | `roles` | `id` | — | Stores `ROLE_STUDENT`, `ROLE_TEACHER`, `ROLE_ADMIN` with description. |
| 2 | `departments` | `id` | `head_user_id → users.id` (nullable) | Academic & service departments (CSE, ECE, Admin, Library, Hostel, IT, Transport, etc.). |
| 3 | `users` | `id` | `role_id → roles.id`, `department_id → departments.id` | Common login table (`email` UNIQUE, BCrypt `password_hash`, `is_active`). |
| 4 | `student_profiles` | `id` | `user_id → users.id` (1:1 UNIQUE), `course_id → courses.id` | Register number, semester, academic year, attendance %, graduation year. |
| 5 | `faculty_profiles` | `id` | `user_id → users.id` (1:1 UNIQUE) | Employee ID, designation, specialization, office room, cabin hours. |

### B. Academic & Campus Life Modules
| # | Table | Primary Key | Foreign Keys / Relationships | Purpose |
|---|---|---|---|---|
| 6 | `courses` | `id` | `department_id → departments.id` | Degree programs (e.g., BCA, B.Tech CSE, MCA). |
| 7 | `subjects` | `id` | `course_id → courses.id`, `faculty_profile_id → faculty_profiles.id` | Subject code, name, semester, credits, assigned faculty. |
| 8 | `enrollments` | `id` | `student_profile_id → student_profiles.id`, `subject_id → subjects.id` | Unique student-subject enrollment + attendance % per subject. |
| 9 | `assignments` | `id` | `subject_id → subjects.id`, `created_by → users.id` | Academic coursework assignments & due dates. |
| 10 | `tasks` | `id` | `user_id → users.id`, `assignment_id → assignments.id` (nullable) | Personal reminders & pending assignment tasks (CRUD). |
| 11 | `announcements` | `id` | `department_id → departments.id` (nullable = campus-wide), `created_by → users.id` | College, department, exam, placement & urgent notices. |
| 12 | `events` | `id` | `department_id → departments.id` (nullable), `created_by → users.id` | Exams, workshops, holidays, club events with start/end timestamps. |
| 13 | `resources` | `id` | `subject_id → subjects.id` (nullable), `uploaded_by → users.id` | Study materials, PDFs, notes, external links, download counts. |
| 14 | `service_balances` | `id` | `student_user_id → users.id` | Optional college-configured service charges (ID card, key replacement) & status. |

### C. Communication & Notifications
| # | Table | Primary Key | Foreign Keys / Relationships | Purpose |
|---|---|---|---|---|
| 15 | `messages` | `id` | `sender_id → users.id`, `recipient_id → users.id`, `complaint_id → complaints.id` (nullable) | Direct & complaint-linked messages with `is_read` status. |
| 16 | `notifications` | `id` | `user_id → users.id`, `related_entity_type`, `related_entity_id` | In-app alerts for complaints, announcements, tasks, events (`is_read`). |

### D. Grievance Management Core
| # | Table | Primary Key | Foreign Keys / Relationships | Purpose |
|---|---|---|---|---|
| 17 | `complaint_categories` | `id` | — | 10 categories: Academic, Administration, Infrastructure, Library, Hostel, Laboratory, Transport, Harassment, IT Support, Other. |
| 18 | `complaints` | `id` | `student_id → users.id`, `category_id → complaint_categories.id`, `department_id → departments.id` | Unique `complaint_code`, 4 priorities, 9 statuses (incl. `AWAITING_STUDENT_RESPONSE`), anonymous flag, SLA due date, escalation flags. |
| 19 | `complaint_assignments` | `id` | `complaint_id → complaints.id`, `department_id → departments.id`, `teacher_id → users.id`, `assigned_by → users.id` | Active & historical routing to teachers/departments (`is_active`). |
| 20 | `complaint_history` | `id` | `complaint_id → complaints.id`, `changed_by → users.id` | Immutable status timeline (`old_status`, `new_status`, public comment, private `is_internal` flag). |
| 21 | `complaint_attachments` | `id` | `complaint_id → complaints.id`, `uploaded_by → users.id` | Safe file metadata (UUID `stored_filename`, MIME type, size bytes, path outside web root). |
| 22 | `feedback` | `id` | `complaint_id → complaints.id` (1:1 UNIQUE), `student_id → users.id` | Post-resolution rating (1–5) and student review comment. |

### E. Security, Monitoring & Personalization
| # | Table | Primary Key | Foreign Keys / Relationships | Purpose |
|---|---|---|---|---|
| 23 | `audit_logs` | `id` | `actor_user_id → users.id` (nullable) | Tracks logins, assignments, escalations, exports, role edits, and anonymous-case access. |
| 24 | `dashboard_preferences` *(supporting)* | `id` | `user_id → users.id` | Saves customized widget order, hidden widgets, and sidebar shortcuts in MySQL. |
| 25 | `system_settings` *(supporting)* | `id` | `updated_by → users.id` | Configurable domain, SLA hours per priority, max upload size, escalation toggle. |

---

## Why This Design Is Clean & Safe
- **Zero data duplication:** Student profile info, department names, and categories are stored once and referenced by ID.
- **Clear separation:** Academic `assignments` never collide with grievance `complaint_assignments`.
- **Safe anonymity:** `complaints.is_anonymous = 1` hides student identity in Teacher/non-owner API DTOs while letting authorized Admins audit severe harassment/safety cases with a mandatory `audit_logs` entry.
- **Fast queries:** Indexes will be placed on `email`, `complaint_code`, `status`, `priority`, `department_id`, `due_at`, `(user_id, is_read)`, and `FULLTEXT(title, description)` during **Phase 6**.
