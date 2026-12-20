-- ============================================================================
-- CampusCare - Smart Campus Portal & Grievance Management System
-- File: database/schema.sql
-- Purpose: Complete normalized MySQL schema (23 core + 2 supporting tables)
-- Compatible with: MySQL 8.0+ / MySQL 9.x / MySQL Workbench
-- ============================================================================

CREATE DATABASE IF NOT EXISTS campuscare
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE campuscare;

-- Uncomment the lines below only when you want a completely fresh reset:
-- SET FOREIGN_KEY_CHECKS = 0;
-- DROP TABLE IF EXISTS system_settings, dashboard_preferences, audit_logs,
--     service_balances, feedback, complaint_attachments, complaint_history,
--     complaint_assignments, complaints, complaint_categories, notifications,
--     messages, resources, events, announcements, tasks, assignments,
--     enrollments, subjects, courses, faculty_profiles, student_profiles,
--     users, departments, roles;
-- SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================================
-- 1. ROLES
-- ============================================================================
CREATE TABLE IF NOT EXISTS roles (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name        VARCHAR(30)     NOT NULL,
    description VARCHAR(200)    NULL,
    created_at  TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_roles_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 2. DEPARTMENTS
-- ============================================================================
CREATE TABLE IF NOT EXISTS departments (
    id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    code         VARCHAR(20)     NOT NULL,
    name         VARCHAR(120)    NOT NULL,
    description  VARCHAR(500)    NULL,
    email        VARCHAR(150)    NULL,
    phone        VARCHAR(30)     NULL,
    building     VARCHAR(100)    NULL,
    head_user_id BIGINT UNSIGNED NULL,
    is_active    TINYINT(1)      NOT NULL DEFAULT 1,
    created_at   TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_departments_code (code),
    UNIQUE KEY uk_departments_name (name),
    KEY idx_departments_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 3. USERS
-- ============================================================================
CREATE TABLE IF NOT EXISTS users (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    full_name     VARCHAR(120)    NOT NULL,
    email         VARCHAR(150)    NOT NULL,
    password_hash VARCHAR(255)    NOT NULL,
    role_id       BIGINT UNSIGNED NOT NULL,
    department_id BIGINT UNSIGNED NULL,
    phone         VARCHAR(25)     NULL,
    avatar_url    VARCHAR(255)    NULL,
    is_active     TINYINT(1)      NOT NULL DEFAULT 1,
    last_login_at TIMESTAMP       NULL,
    created_at    TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email),
    KEY idx_users_role (role_id),
    KEY idx_users_dept (department_id),
    KEY idx_users_active (is_active),
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles (id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_users_department FOREIGN KEY (department_id) REFERENCES departments (id) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

ALTER TABLE departments
    ADD CONSTRAINT fk_departments_head_user
    FOREIGN KEY (head_user_id) REFERENCES users (id) ON UPDATE CASCADE ON DELETE SET NULL;

-- ============================================================================
-- 4. COURSES
-- ============================================================================
CREATE TABLE IF NOT EXISTS courses (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    code            VARCHAR(20)     NOT NULL,
    name            VARCHAR(140)    NOT NULL,
    department_id   BIGINT UNSIGNED NOT NULL,
    duration_years  TINYINT UNSIGNED NOT NULL DEFAULT 3,
    total_semesters TINYINT UNSIGNED NOT NULL DEFAULT 6,
    is_active       TINYINT(1)      NOT NULL DEFAULT 1,
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_courses_code (code),
    KEY idx_courses_dept (department_id),
    CONSTRAINT fk_courses_dept FOREIGN KEY (department_id) REFERENCES departments (id) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 5. STUDENT_PROFILES
-- ============================================================================
CREATE TABLE IF NOT EXISTS student_profiles (
    id                    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id               BIGINT UNSIGNED NOT NULL,
    course_id             BIGINT UNSIGNED NULL,
    register_number       VARCHAR(40)     NOT NULL,
    semester              VARCHAR(25)     NOT NULL DEFAULT '1st Semester',
    academic_year         VARCHAR(20)     NOT NULL DEFAULT '2026-2027',
    attendance_percentage DECIMAL(5,2)    NULL,
    graduation_year       SMALLINT UNSIGNED NULL,
    advisor_name          VARCHAR(120)    NULL,
    hostel_resident       TINYINT(1)      NOT NULL DEFAULT 0,
    room_number           VARCHAR(30)     NULL,
    created_at            TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at            TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_user (user_id),
    UNIQUE KEY uk_student_reg_no (register_number),
    KEY idx_student_course (course_id),
    CONSTRAINT chk_attendance_range CHECK (attendance_percentage IS NULL OR (attendance_percentage BETWEEN 0 AND 100)),
    CONSTRAINT fk_student_user FOREIGN KEY (user_id) REFERENCES users (id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_student_course FOREIGN KEY (course_id) REFERENCES courses (id) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 6. FACULTY_PROFILES
-- ============================================================================
CREATE TABLE IF NOT EXISTS faculty_profiles (
    id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id        BIGINT UNSIGNED NOT NULL,
    employee_id    VARCHAR(40)     NOT NULL,
    designation    VARCHAR(100)    NOT NULL DEFAULT 'Assistant Professor',
    specialization VARCHAR(160)    NULL,
    office_room    VARCHAR(60)     NULL,
    cabin_hours    VARCHAR(100)    NULL,
    created_at     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_faculty_user (user_id),
    UNIQUE KEY uk_faculty_emp_id (employee_id),
    CONSTRAINT fk_faculty_user FOREIGN KEY (user_id) REFERENCES users (id) ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 7. SUBJECTS
-- ============================================================================
CREATE TABLE IF NOT EXISTS subjects (
    id                 BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    code               VARCHAR(20)     NOT NULL,
    name               VARCHAR(140)    NOT NULL,
    course_id          BIGINT UNSIGNED NOT NULL,
    faculty_profile_id BIGINT UNSIGNED NULL,
    semester           VARCHAR(25)     NOT NULL,
    credits            TINYINT UNSIGNED NOT NULL DEFAULT 4,
    description        VARCHAR(400)    NULL,
    created_at         TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_subjects_code (code),
    KEY idx_subjects_course (course_id),
    KEY idx_subjects_faculty (faculty_profile_id),
    CONSTRAINT fk_subjects_course FOREIGN KEY (course_id) REFERENCES courses (id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_subjects_faculty FOREIGN KEY (faculty_profile_id) REFERENCES faculty_profiles (id) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 8. ENROLLMENTS
-- ============================================================================
CREATE TABLE IF NOT EXISTS enrollments (
    id                    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    student_profile_id    BIGINT UNSIGNED NOT NULL,
    subject_id            BIGINT UNSIGNED NOT NULL,
    attendance_percentage DECIMAL(5,2)    NULL,
    progress_percentage   DECIMAL(5,2)    NOT NULL DEFAULT 0.00,
    enrolled_at           TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_enrollment_unique (student_profile_id, subject_id),
    KEY idx_enroll_subject (subject_id),
    CONSTRAINT fk_enroll_student FOREIGN KEY (student_profile_id) REFERENCES student_profiles (id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_enroll_subject FOREIGN KEY (subject_id) REFERENCES subjects (id) ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 9. ASSIGNMENTS (Academic Coursework Assignments)
-- ============================================================================
CREATE TABLE IF NOT EXISTS assignments (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    subject_id  BIGINT UNSIGNED NOT NULL,
    title       VARCHAR(180)    NOT NULL,
    description TEXT            NULL,
    due_date    TIMESTAMP       NOT NULL,
    max_marks   INT UNSIGNED    NOT NULL DEFAULT 25,
    created_by  BIGINT UNSIGNED NULL,
    created_at  TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_acad_assign_subject (subject_id),
    KEY idx_acad_assign_due (due_date),
    CONSTRAINT fk_acad_assign_subject FOREIGN KEY (subject_id) REFERENCES subjects (id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_acad_assign_creator FOREIGN KEY (created_by) REFERENCES users (id) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 10. TASKS (Personal Reminders & Assignment Tasks)
-- ============================================================================
CREATE TABLE IF NOT EXISTS tasks (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id       BIGINT UNSIGNED NOT NULL,
    assignment_id BIGINT UNSIGNED NULL,
    title         VARCHAR(180)    NOT NULL,
    description   VARCHAR(500)    NULL,
    task_type     ENUM('ASSIGNMENT', 'REMINDER', 'PERSONAL', 'STUDY') NOT NULL DEFAULT 'PERSONAL',
    priority      ENUM('LOW', 'MEDIUM', 'HIGH') NOT NULL DEFAULT 'MEDIUM',
    due_date      TIMESTAMP       NULL,
    is_completed  TINYINT(1)      NOT NULL DEFAULT 0,
    completed_at  TIMESTAMP       NULL,
    created_at    TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_tasks_user_done (user_id, is_completed),
    KEY idx_tasks_due (due_date),
    CONSTRAINT fk_tasks_user FOREIGN KEY (user_id) REFERENCES users (id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_tasks_assignment FOREIGN KEY (assignment_id) REFERENCES assignments (id) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 11. ANNOUNCEMENTS
-- ============================================================================
CREATE TABLE IF NOT EXISTS announcements (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    title         VARCHAR(180)    NOT NULL,
    body          TEXT            NOT NULL,
    category      ENUM('COLLEGE', 'DEPARTMENT', 'EXAM', 'PLACEMENT', 'IMPORTANT') NOT NULL DEFAULT 'COLLEGE',
    department_id BIGINT UNSIGNED NULL,
    is_pinned     TINYINT(1)      NOT NULL DEFAULT 0,
    created_by    BIGINT UNSIGNED NULL,
    published_at  TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at    TIMESTAMP       NULL,
    created_at    TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_ann_category (category),
    KEY idx_ann_dept (department_id),
    KEY idx_ann_published (published_at),
    CONSTRAINT fk_ann_dept FOREIGN KEY (department_id) REFERENCES departments (id) ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_ann_creator FOREIGN KEY (created_by) REFERENCES users (id) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 12. EVENTS
-- ============================================================================
CREATE TABLE IF NOT EXISTS events (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    title         VARCHAR(180)    NOT NULL,
    description   TEXT            NULL,
    event_type    ENUM('EVENT', 'EXAM', 'DEADLINE', 'WORKSHOP', 'HOLIDAY', 'CLUB') NOT NULL DEFAULT 'EVENT',
    location      VARCHAR(150)    NULL,
    department_id BIGINT UNSIGNED NULL,
    start_at      TIMESTAMP       NOT NULL,
    end_at        TIMESTAMP       NULL,
    created_by    BIGINT UNSIGNED NULL,
    created_at    TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_events_type (event_type),
    KEY idx_events_start (start_at),
    KEY idx_events_dept (department_id),
    CONSTRAINT fk_events_dept FOREIGN KEY (department_id) REFERENCES departments (id) ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_events_creator FOREIGN KEY (created_by) REFERENCES users (id) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 13. RESOURCES
-- ============================================================================
CREATE TABLE IF NOT EXISTS resources (
    id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    title          VARCHAR(180)    NOT NULL,
    description    VARCHAR(500)    NULL,
    resource_type  ENUM('STUDY_MATERIAL', 'NOTES', 'PDF', 'ASSIGNMENT_DOC', 'LINK') NOT NULL DEFAULT 'STUDY_MATERIAL',
    subject_id     BIGINT UNSIGNED NULL,
    department_id  BIGINT UNSIGNED NULL,
    file_url       VARCHAR(500)    NULL,
    external_url   VARCHAR(500)    NULL,
    stored_filename VARCHAR(255)   NULL,
    download_count INT UNSIGNED    NOT NULL DEFAULT 0,
    uploaded_by    BIGINT UNSIGNED NULL,
    created_at     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_res_subject (subject_id),
    KEY idx_res_dept (department_id),
    KEY idx_res_type (resource_type),
    CONSTRAINT fk_res_subject FOREIGN KEY (subject_id) REFERENCES subjects (id) ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_res_dept FOREIGN KEY (department_id) REFERENCES departments (id) ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_res_uploader FOREIGN KEY (uploaded_by) REFERENCES users (id) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 14. SERVICE_BALANCES (Optional College-Configured Charges/Dues)
-- ============================================================================
CREATE TABLE IF NOT EXISTS service_balances (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    student_user_id BIGINT UNSIGNED NOT NULL,
    title           VARCHAR(160)    NOT NULL,
    description     VARCHAR(400)    NULL,
    amount          DECIMAL(10,2)   NOT NULL,
    currency        VARCHAR(10)     NOT NULL DEFAULT 'INR',
    status          ENUM('PENDING', 'PAID', 'WAIVED') NOT NULL DEFAULT 'PENDING',
    due_date        DATE            NULL,
    paid_at         TIMESTAMP       NULL,
    reference_no    VARCHAR(60)     NULL,
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_balances_student (student_user_id),
    KEY idx_balances_status (status),
    CONSTRAINT chk_balance_amount CHECK (amount >= 0),
    CONSTRAINT fk_balances_student FOREIGN KEY (student_user_id) REFERENCES users (id) ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 15. COMPLAINT_CATEGORIES (10 required categories)
-- ============================================================================
CREATE TABLE IF NOT EXISTS complaint_categories (
    id                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name              VARCHAR(80)     NOT NULL,
    description       VARCHAR(400)    NULL,
    default_priority  ENUM('LOW', 'MEDIUM', 'HIGH', 'URGENT') NOT NULL DEFAULT 'MEDIUM',
    default_sla_hours INT UNSIGNED    NOT NULL DEFAULT 120,
    keywords          VARCHAR(500)    NULL,
    is_active         TINYINT(1)      NOT NULL DEFAULT 1,
    created_at        TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_comp_cat_name (name),
    CONSTRAINT chk_comp_cat_sla CHECK (default_sla_hours > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 16. COMPLAINTS (9 statuses, 4 priorities, anonymous & SLA escalation)
-- ============================================================================
CREATE TABLE IF NOT EXISTS complaints (
    id                  BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    complaint_code      VARCHAR(30)     NOT NULL,
    student_id          BIGINT UNSIGNED NOT NULL,
    category_id         BIGINT UNSIGNED NOT NULL,
    department_id       BIGINT UNSIGNED NULL,
    title               VARCHAR(180)    NOT NULL,
    description         TEXT            NOT NULL,
    priority            ENUM('LOW', 'MEDIUM', 'HIGH', 'URGENT') NOT NULL DEFAULT 'MEDIUM',
    suggested_category  VARCHAR(80)     NULL,
    suggested_priority  ENUM('LOW', 'MEDIUM', 'HIGH', 'URGENT') NULL,
    status              ENUM(
                            'SUBMITTED',
                            'ASSIGNED',
                            'UNDER_REVIEW',
                            'IN_PROGRESS',
                            'AWAITING_STUDENT_RESPONSE',
                            'RESOLVED',
                            'CLOSED',
                            'REOPENED',
                            'REJECTED'
                        ) NOT NULL DEFAULT 'SUBMITTED',
    is_anonymous        TINYINT(1)      NOT NULL DEFAULT 0,
    is_escalated        TINYINT(1)      NOT NULL DEFAULT 0,
    escalation_reason   VARCHAR(400)    NULL,
    escalated_at        TIMESTAMP       NULL,
    due_at              TIMESTAMP       NULL,
    resolved_at         TIMESTAMP       NULL,
    closed_at           TIMESTAMP       NULL,
    resolution_summary  TEXT            NULL,
    reopen_reason       VARCHAR(500)    NULL,
    reopen_count        INT UNSIGNED    NOT NULL DEFAULT 0,
    created_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_complaints_code (complaint_code),
    KEY idx_complaints_student (student_id),
    KEY idx_complaints_category (category_id),
    KEY idx_complaints_dept (department_id),
    KEY idx_complaints_status (status),
    KEY idx_complaints_priority (priority),
    KEY idx_complaints_due_at (due_at),
    KEY idx_complaints_escalated (is_escalated),
    KEY idx_complaints_created (created_at),
    FULLTEXT KEY ft_complaints_search (title, description),
    CONSTRAINT fk_complaints_student FOREIGN KEY (student_id) REFERENCES users (id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_complaints_category FOREIGN KEY (category_id) REFERENCES complaint_categories (id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_complaints_dept FOREIGN KEY (department_id) REFERENCES departments (id) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 17. COMPLAINT_ASSIGNMENTS
-- ============================================================================
CREATE TABLE IF NOT EXISTS complaint_assignments (
    id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    complaint_id     BIGINT UNSIGNED NOT NULL,
    department_id    BIGINT UNSIGNED NOT NULL,
    teacher_id       BIGINT UNSIGNED NULL,
    assigned_by      BIGINT UNSIGNED NOT NULL,
    assignment_notes VARCHAR(500)    NULL,
    is_active        TINYINT(1)      NOT NULL DEFAULT 1,
    assigned_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    unassigned_at    TIMESTAMP       NULL,
    created_at       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_ca_complaint (complaint_id),
    KEY idx_ca_teacher_active (teacher_id, is_active),
    KEY idx_ca_dept_active (department_id, is_active),
    CONSTRAINT fk_ca_complaint FOREIGN KEY (complaint_id) REFERENCES complaints (id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_ca_dept FOREIGN KEY (department_id) REFERENCES departments (id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_ca_teacher FOREIGN KEY (teacher_id) REFERENCES users (id) ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_ca_assigned_by FOREIGN KEY (assigned_by) REFERENCES users (id) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 18. COMPLAINT_HISTORY
-- ============================================================================
CREATE TABLE IF NOT EXISTS complaint_history (
    id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    complaint_id BIGINT UNSIGNED NOT NULL,
    changed_by   BIGINT UNSIGNED NULL,
    old_status   VARCHAR(40)     NULL,
    new_status   VARCHAR(40)     NOT NULL,
    action_type  VARCHAR(50)     NOT NULL DEFAULT 'STATUS_CHANGE',
    comment      TEXT            NULL,
    is_internal  TINYINT(1)      NOT NULL DEFAULT 0,
    created_at   TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_ch_complaint_time (complaint_id, created_at),
    KEY idx_ch_internal (is_internal),
    CONSTRAINT fk_ch_complaint FOREIGN KEY (complaint_id) REFERENCES complaints (id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_ch_actor FOREIGN KEY (changed_by) REFERENCES users (id) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 19. COMPLAINT_ATTACHMENTS
-- ============================================================================
CREATE TABLE IF NOT EXISTS complaint_attachments (
    id                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    complaint_id      BIGINT UNSIGNED NOT NULL,
    uploaded_by       BIGINT UNSIGNED NOT NULL,
    original_filename VARCHAR(255)    NOT NULL,
    stored_filename   VARCHAR(255)    NOT NULL,
    storage_path      VARCHAR(500)    NOT NULL,
    content_type      VARCHAR(100)    NOT NULL,
    file_size_bytes   BIGINT UNSIGNED NOT NULL,
    created_at        TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_attach_stored (stored_filename),
    KEY idx_attach_complaint (complaint_id),
    CONSTRAINT chk_attach_size CHECK (file_size_bytes > 0),
    CONSTRAINT fk_attach_complaint FOREIGN KEY (complaint_id) REFERENCES complaints (id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_attach_uploader FOREIGN KEY (uploaded_by) REFERENCES users (id) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 20. FEEDBACK
-- ============================================================================
CREATE TABLE IF NOT EXISTS feedback (
    id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    complaint_id BIGINT UNSIGNED NOT NULL,
    student_id   BIGINT UNSIGNED NOT NULL,
    rating       TINYINT UNSIGNED NOT NULL,
    comment      VARCHAR(1000)   NULL,
    created_at   TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_feedback_complaint (complaint_id),
    KEY idx_feedback_rating (rating),
    CONSTRAINT chk_feedback_rating CHECK (rating BETWEEN 1 AND 5),
    CONSTRAINT fk_feedback_complaint FOREIGN KEY (complaint_id) REFERENCES complaints (id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_feedback_student FOREIGN KEY (student_id) REFERENCES users (id) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 21. MESSAGES
-- ============================================================================
CREATE TABLE IF NOT EXISTS messages (
    id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    sender_id    BIGINT UNSIGNED NOT NULL,
    recipient_id BIGINT UNSIGNED NOT NULL,
    complaint_id BIGINT UNSIGNED NULL,
    subject      VARCHAR(160)    NULL,
    body         TEXT            NOT NULL,
    is_read      TINYINT(1)      NOT NULL DEFAULT 0,
    read_at      TIMESTAMP       NULL,
    created_at   TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_msg_recipient_read (recipient_id, is_read),
    KEY idx_msg_sender (sender_id),
    KEY idx_msg_complaint (complaint_id),
    CONSTRAINT fk_msg_sender FOREIGN KEY (sender_id) REFERENCES users (id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_msg_recipient FOREIGN KEY (recipient_id) REFERENCES users (id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_msg_complaint FOREIGN KEY (complaint_id) REFERENCES complaints (id) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 22. NOTIFICATIONS
-- ============================================================================
CREATE TABLE IF NOT EXISTS notifications (
    id                  BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id             BIGINT UNSIGNED NOT NULL,
    title               VARCHAR(160)    NOT NULL,
    message             VARCHAR(600)    NOT NULL,
    type                ENUM('COMPLAINT', 'ANNOUNCEMENT', 'EVENT', 'TASK', 'MESSAGE', 'ESCALATION', 'SYSTEM') NOT NULL DEFAULT 'SYSTEM',
    related_entity_type VARCHAR(40)     NULL,
    related_entity_id   BIGINT UNSIGNED NULL,
    is_read             TINYINT(1)      NOT NULL DEFAULT 0,
    read_at             TIMESTAMP       NULL,
    created_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_notif_user_read (user_id, is_read),
    KEY idx_notif_created (created_at),
    CONSTRAINT fk_notif_user FOREIGN KEY (user_id) REFERENCES users (id) ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 23. AUDIT_LOGS
-- ============================================================================
CREATE TABLE IF NOT EXISTS audit_logs (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    actor_user_id BIGINT UNSIGNED NULL,
    action        VARCHAR(80)     NOT NULL,
    entity_type   VARCHAR(60)     NOT NULL,
    entity_id     BIGINT UNSIGNED NULL,
    ip_address    VARCHAR(45)     NULL,
    details       VARCHAR(1000)   NULL,
    created_at    TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_audit_actor (actor_user_id),
    KEY idx_audit_action (action),
    KEY idx_audit_created (created_at),
    CONSTRAINT fk_audit_actor FOREIGN KEY (actor_user_id) REFERENCES users (id) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 24. DASHBOARD_PREFERENCES (Supporting - MySQL-persisted widget & shortcuts)
-- ============================================================================
CREATE TABLE IF NOT EXISTS dashboard_preferences (
    id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id        BIGINT UNSIGNED NOT NULL,
    widget_order   TEXT            NULL,
    hidden_widgets TEXT            NULL,
    shortcuts_json TEXT            NULL,
    updated_at     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_pref_user (user_id),
    CONSTRAINT fk_pref_user FOREIGN KEY (user_id) REFERENCES users (id) ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 25. SYSTEM_SETTINGS (Supporting - Admin configuration)
-- ============================================================================
CREATE TABLE IF NOT EXISTS system_settings (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    setting_key   VARCHAR(80)     NOT NULL,
    setting_value VARCHAR(500)    NOT NULL,
    description   VARCHAR(300)    NULL,
    updated_by    BIGINT UNSIGNED NULL,
    updated_at    TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_key (setting_key),
    CONSTRAINT fk_sys_updated_by FOREIGN KEY (updated_by) REFERENCES users (id) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
