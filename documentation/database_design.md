# CampusCare — Database Design Guide

**Database Name:** `campuscare`  
**Engine:** InnoDB (required for foreign keys & transactions)  
**Character Set:** `utf8mb4` (supports names, symbols, and international characters safely)

---

## Why Normalization Matters (Simple Explanation)

Instead of putting student names, department emails, and teacher details into every single complaint row (which wastes space and causes inconsistent edits), we split data into focused tables linked by **Foreign Keys**:

- If a department changes its email, we update **1 row** in `departments` instead of 500 complaints.
- Each table has a **single clear job**.
- **Unique constraints** prevent duplicate emails, roll numbers, or ticket codes (`CC-2026-0001`).
- **Indexes** make search, filtering, and dashboard count queries fast even with thousands of complaints.

---

## Tables Overview

### Core Required Tables (1–10)

| # | Table | Purpose | Key Constraints & Indexes |
|---|---|---|---|
| 1 | `departments` | Academic & campus service departments | `UNIQUE(code)`, `UNIQUE(name)`, FK `head_user_id -> users(id)` |
| 2 | `users` | Students, Teachers, and Admins | `UNIQUE(email)`, `UNIQUE(student_roll_no)`, `UNIQUE(employee_id)`, `ENUM('STUDENT','TEACHER','ADMIN')`, BCrypt `password_hash` |
| 3 | `categories` | Complaint categories + default priority/SLA | `UNIQUE(name)`, `CHECK(default_sla_hours > 0)` |
| 4 | `complaints` | Core grievance tickets | `UNIQUE(complaint_code)`, `FULLTEXT(title, description)`, status/priority/department/date indexes |
| 5 | `assignments` | Active & historical complaint assignments | Tracks `complaint_id`, `department_id`, `teacher_id`, `assigned_by`, `is_active` |
| 6 | `complaint_history` | Immutable status timeline & internal notes | `is_internal = 1` hides private staff notes from students |
| 7 | `complaint_attachments` | Secure file upload metadata | `UNIQUE(stored_filename)` (UUID), `CHECK(file_size_bytes > 0)` |
| 8 | `notifications` | User alerts (status updates, escalations) | Composite index `(user_id, is_read)` for fast unread badge counts |
| 9 | `feedback` | Post-resolution rating (1–5) & comment | `UNIQUE(complaint_id)` (1 review per complaint), `CHECK(rating BETWEEN 1 AND 5)` |
| 10 | `audit_logs` | Security & admin action trail | Actor, action, entity type/ID, IP address, details, timestamp |

### Supporting Tables (11–12)

| # | Table | Purpose |
|---|---|---|
| 11 | `complaint_messages` | Enables the real **Messages** thread between student and assigned staff |
| 12 | `system_settings` | Stores Admin-managed configuration (email domain, SLA hours, max upload MB, escalation toggle) |

---

## Handling the Circular Foreign Key

`departments.head_user_id` points to `users.id`, AND `users.department_id` points to `departments.id`.
MySQL won't let you reference a table that doesn't exist yet, so `schema.sql` does this cleanly in 3 steps:
1. Create `departments` (without the FK yet).
2. Create `users` (with FK to `departments`).
3. Run `ALTER TABLE departments ADD CONSTRAINT fk_departments_head_user ...`

---

## Important Security Notes

- **Never store plain-text passwords.** Every password in `users.password_hash` is a BCrypt hash.
- **Anonymous complaints:** The `student_id` is kept strictly for ticket ownership, notifications, and authorized safety investigations. API responses (built in Phases 3–5) will strip student identity before returning anonymous complaints to teachers or unauthorized users.
- **File uploads:** Actual uploaded files are stored outside the public frontend folder using UUID names (`stored_filename`), preventing path traversal or malicious script execution.
- **SQL Injection Prevention:** Always use Spring Data JPA / parameterized queries — never concatenate user text into SQL strings.

---

## Sample Query Checks (Run in MySQL Workbench)

```sql
USE campuscare;

-- Count users by role
SELECT role, COUNT(*) AS total FROM users GROUP BY role;

-- Count complaints by status
SELECT status, COUNT(*) AS total FROM complaints GROUP BY status;

-- View active assignments with department & teacher names
SELECT c.complaint_code, c.title, c.status, d.name AS department, u.full_name AS assigned_teacher
FROM assignments a
JOIN complaints c ON c.id = a.complaint_id
JOIN departments d ON d.id = a.department_id
LEFT JOIN users u ON u.id = a.teacher_id
WHERE a.is_active = 1;
```
