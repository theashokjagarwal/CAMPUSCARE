-- ============================================================================
-- CampusCare - Smart Campus Portal & Grievance Management System
-- File: database/sample_data.sql
--
-- DEMO LOGIN CREDENTIALS (BCrypt cost-10 hashes stored below):
--   Admin   : admin@campuscare.edu          / Admin@123
--   Teacher : dr.sharma@campuscare.edu      / Teacher@123
--   Teacher : prof.nair@campuscare.edu      / Teacher@123
--   Teacher : dr.patel@campuscare.edu       / Teacher@123
--   Teacher : ms.verma@campuscare.edu       / Teacher@123
--   Student : aarav.mehta@campuscare.edu    / Student@123
--   Student : priya.iyer@campuscare.edu     / Student@123
--   Student : rohan.das@campuscare.edu      / Student@123
--   Student : sneha.kulkarni@campuscare.edu / Student@123
--   Student : kabir.singh@campuscare.edu    / Student@123
-- ============================================================================

USE campuscare;

-- 1. ROLES
INSERT INTO roles (id, name, description) VALUES
(1, 'ROLE_STUDENT', 'Student access to campus portal widgets and own complaints.'),
(2, 'ROLE_TEACHER', 'Faculty access to assigned complaints, department scope, and coursework.'),
(3, 'ROLE_ADMIN',   'Full administrative access to users, complaints, campus content, and reports.');

-- 2. DEPARTMENTS
INSERT INTO departments (id, code, name, description, email, phone, building, is_active) VALUES
(1, 'CS',    'Computer Science & BCA',     'BCA, B.Sc CS, labs, academic counseling, and projects.',     'cs@campuscare.edu',       '+91-80-4000-1001', 'Academic Block A', 1),
(2, 'ECE',   'Electronics & Comm.',        'ECE curriculum, circuits labs, and assessments.',            'ece@campuscare.edu',      '+91-80-4000-1002', 'Academic Block B', 1),
(3, 'ADMIN', 'Administration & Registrar', 'Fees, ID cards, bonafide certificates, and exam office.',    'admin@campuscare.edu',    '+91-80-4000-1003', 'Main Admin Wing',  1),
(4, 'IT',    'Campus IT & Infrastructure', 'Wi-Fi, LMS, projectors, classrooms, and power backup.',      'it@campuscare.edu',       '+91-80-4000-1004', 'Tech Center',      1),
(5, 'LIB',   'Central Library',            'Books, e-journals, study halls, and library cards.',         'library@campuscare.edu',  '+91-80-4000-1005', 'Knowledge Hub',    1),
(6, 'HST',   'Hostel & Transport',         'Hostel rooms, mess quality, security, and campus buses.',    'hostel@campuscare.edu',   '+91-80-4000-1006', 'Hostel Office',    1);

-- 3. USERS (BCrypt cost-10 hashes — never plain text)
INSERT INTO users (id, full_name, email, password_hash, role_id, department_id, phone, is_active) VALUES
(1,  'Dr. Vikram Rao',    'admin@campuscare.edu',          '$2a$10$rI9DH5.qEZdYfI0yw0VrNOmGw06CFQg6TwcX6rnGyukM8KbQIXDsm', 3, 3, '+91-9820011001', 1),
(2,  'Dr. Ananya Sharma', 'dr.sharma@campuscare.edu',      '$2a$10$ZFbHIRrnsA7lncSEyF7uquoBoCEF2s.qAFWuWo4ngDtXVWDaNh9ju', 2, 1, '+91-9820011011', 1),
(3,  'Prof. Suresh Nair', 'prof.nair@campuscare.edu',      '$2a$10$ZFbHIRrnsA7lncSEyF7uquoBoCEF2s.qAFWuWo4ngDtXVWDaNh9ju', 2, 4, '+91-9820011012', 1),
(4,  'Dr. Meera Patel',   'dr.patel@campuscare.edu',       '$2a$10$ZFbHIRrnsA7lncSEyF7uquoBoCEF2s.qAFWuWo4ngDtXVWDaNh9ju', 2, 5, '+91-9820011013', 1),
(5,  'Ms. Kavita Verma',  'ms.verma@campuscare.edu',       '$2a$10$ZFbHIRrnsA7lncSEyF7uquoBoCEF2s.qAFWuWo4ngDtXVWDaNh9ju', 2, 6, '+91-9820011014', 1),
(6,  'Aarav Mehta',       'aarav.mehta@campuscare.edu',    '$2a$10$wWRvFYnGyOmjCD/TA.uAH.pRkYRPebjgSax2Sq8wuPEYpOPrtx5RO', 1, 1, '+91-9811122001', 1),
(7,  'Priya Iyer',        'priya.iyer@campuscare.edu',     '$2a$10$wWRvFYnGyOmjCD/TA.uAH.pRkYRPebjgSax2Sq8wuPEYpOPrtx5RO', 1, 1, '+91-9811122002', 1),
(8,  'Rohan Das',         'rohan.das@campuscare.edu',      '$2a$10$wWRvFYnGyOmjCD/TA.uAH.pRkYRPebjgSax2Sq8wuPEYpOPrtx5RO', 1, 2, '+91-9811122003', 1),
(9,  'Sneha Kulkarni',    'sneha.kulkarni@campuscare.edu', '$2a$10$wWRvFYnGyOmjCD/TA.uAH.pRkYRPebjgSax2Sq8wuPEYpOPrtx5RO', 1, 2, '+91-9811122004', 1),
(10, 'Kabir Singh',       'kabir.singh@campuscare.edu',    '$2a$10$wWRvFYnGyOmjCD/TA.uAH.pRkYRPebjgSax2Sq8wuPEYpOPrtx5RO', 1, 1, '+91-9811122005', 1);

UPDATE departments SET head_user_id = 2 WHERE id = 1;
UPDATE departments SET head_user_id = 1 WHERE id = 3;
UPDATE departments SET head_user_id = 3 WHERE id = 4;
UPDATE departments SET head_user_id = 4 WHERE id = 5;
UPDATE departments SET head_user_id = 5 WHERE id = 6;

-- 4. COURSES
INSERT INTO courses (id, code, name, department_id, duration_years, total_semesters, is_active) VALUES
(1, 'BCA',   'Bachelor of Computer Applications',  1, 3, 6, 1),
(2, 'BTECH-EC', 'B.Tech Electronics & Comm.',      2, 4, 8, 1);

-- 5. STUDENT_PROFILES
INSERT INTO student_profiles (id, user_id, course_id, register_number, semester, academic_year, attendance_percentage, graduation_year, advisor_name, hostel_resident, room_number) VALUES
(1, 6,  1, 'BCA2024001', '5th Semester', '2026-2027', 89.50, 2027, 'Dr. Ananya Sharma', 1, 'B-204'),
(2, 7,  1, 'BCA2024014', '5th Semester', '2026-2027', 93.20, 2027, 'Dr. Ananya Sharma', 0, NULL),
(3, 8,  2, 'ECE2024008', '3rd Semester', '2026-2027', 82.00, 2028, 'Prof. Suresh Nair', 1, 'C-312'),
(4, 9,  2, 'ECE2023019', '7th Semester', '2026-2027', 91.00, 2027, 'Prof. Suresh Nair', 1, 'A-108'),
(5, 10, 1, 'BCA2025027', '1st Semester', '2026-2027', 86.75, 2028, 'Dr. Ananya Sharma', 0, NULL);

-- 6. FACULTY_PROFILES
INSERT INTO faculty_profiles (id, user_id, employee_id, designation, specialization, office_room, cabin_hours) VALUES
(1, 2, 'EMP-CS-104',  'Associate Professor', 'Java, Spring Boot & Databases',   'Block A-302', 'Mon–Fri, 2:00 PM – 4:00 PM'),
(2, 3, 'EMP-IT-201',  'Systems Lead',        'Campus Networks & IT Security',   'Tech Hub-104','Mon–Fri, 10:00 AM – 1:00 PM'),
(3, 4, 'EMP-LIB-305', 'Chief Librarian',     'Digital Libraries & Research',    'Library-101', 'Mon–Sat, 9:30 AM – 5:00 PM'),
(4, 5, 'EMP-HST-402', 'Hostel Warden',       'Student Welfare & Operations',    'Hostel-G01',  'Mon–Sat, 9:00 AM – 6:00 PM');

-- 7. SUBJECTS
INSERT INTO subjects (id, code, name, course_id, faculty_profile_id, semester, credits, description) VALUES
(1, 'BCA501', 'Java Full-Stack Development', 1, 1, '5th Semester', 4, 'Core Java, Spring Boot REST APIs, JPA/Hibernate, and Bootstrap frontends.'),
(2, 'BCA502', 'Database Management Systems', 1, 1, '5th Semester', 4, 'Relational modeling, normalization, SQL tuning, and transactions.'),
(3, 'BCA503', 'Computer Networks & Security',1, 2, '5th Semester', 3, 'TCP/IP, routing, firewalls, OWASP basics, and web security.'),
(4, 'BCA504', 'Software Engineering',        1, 1, '5th Semester', 3, 'Agile workflows, SDLC, UML diagrams, testing, and documentation.'),
(5, 'ECE301', 'Digital Electronics',         2, 2, '3rd Semester', 4, 'Combinational & sequential logic circuits and FPGA intro.');

-- 8. ENROLLMENTS
INSERT INTO enrollments (student_profile_id, subject_id, attendance_percentage, progress_percentage) VALUES
(1, 1, 92.00, 74.00),
(1, 2, 88.50, 68.00),
(1, 3, 86.00, 62.00),
(1, 4, 91.50, 80.00),
(2, 1, 95.00, 82.00),
(2, 2, 91.50, 76.00),
(3, 5, 82.00, 55.00),
(5, 1, 86.75, 40.00);

-- 9. ACADEMIC ASSIGNMENTS
INSERT INTO assignments (id, subject_id, title, description, due_date, max_marks, created_by) VALUES
(1, 1, 'Spring Boot REST API Mini-Project', 'Build CRUD endpoints with validation and Postman tests.', DATE_ADD(NOW(), INTERVAL 5 DAY),  25, 2),
(2, 2, 'ER Diagram & 3NF Normalization',    'Submit normalized SQL schema for a university portal.',   DATE_ADD(NOW(), INTERVAL 2 DAY),  20, 2),
(3, 3, 'OWASP Top 10 Security Audit Sheet', 'Document SQLi, XSS, and CSRF mitigations in your app.',   DATE_ADD(NOW(), INTERVAL 9 DAY),  15, 3),
(4, 4, 'Sprint Planning & Test Matrix',     'Prepare phase milestones and test cases for final project.', DATE_ADD(NOW(), INTERVAL 12 DAY), 20, 2);

-- 10. TASKS
INSERT INTO tasks (user_id, assignment_id, title, description, task_type, priority, due_date, is_completed) VALUES
(6, 2, 'Finish 3NF ER Diagram review',        'Double-check foreign keys before submitting on LMS.', 'ASSIGNMENT', 'HIGH',   DATE_ADD(NOW(), INTERVAL 2 DAY), 0),
(6, 1, 'Test login API in Postman',           'Verify JWT Bearer token works on protected routes.',  'STUDY',      'MEDIUM', DATE_ADD(NOW(), INTERVAL 5 DAY), 0),
(6, NULL, 'Collect bonafide certificate',     'Pick up signed copy from Admin Wing counter 2.',      'REMINDER',   'LOW',    DATE_ADD(NOW(), INTERVAL 3 DAY), 0),
(6, NULL, 'Return Algorithm book to library', 'Renew or return before late fee applies.',            'PERSONAL',   'MEDIUM', DATE_SUB(NOW(), INTERVAL 1 DAY), 1),
(2, NULL, 'Review Seminar Hall B projector',  'Confirm IT vendor replaced faulty HDMI splitter.',    'REMINDER',   'HIGH',   DATE_ADD(NOW(), INTERVAL 1 DAY), 0);

-- 11. ANNOUNCEMENTS
INSERT INTO announcements (title, body, category, department_id, is_pinned, created_by, published_at) VALUES
('End-Semester Examination Timetable Published', 'The provisional timetable for December/May examinations is now available under Resources. Verify subject codes and report clashes within 48 hours.', 'EXAM', NULL, 1, 1, DATE_SUB(NOW(), INTERVAL 1 DAY)),
('Campus Placement Drive — Java & Cloud Roles',  'Final-year BCA and B.Tech students with no active backlogs may register before Friday. Pre-placement talk starts at 10:00 AM in Main Auditorium.', 'PLACEMENT', NULL, 1, 1, DATE_SUB(NOW(), INTERVAL 2 DAY)),
('BCA 5th Semester Project Review Schedule',     'Internal project demonstrations for BCA501 begin next Wednesday in Lab 3. Bring your ER diagram, Postman collection, and working demo.', 'DEPARTMENT', 1, 0, 2, DATE_SUB(NOW(), INTERVAL 3 DAY)),
('Scheduled Campus Wi-Fi Maintenance Window',    'Access points in Academic Block A & Lab 2 will undergo firmware upgrades this Saturday from 6:00 PM to 9:00 PM.', 'IMPORTANT', 4, 0, 3, DATE_SUB(NOW(), INTERVAL 6 HOUR)),
('Extended Central Library Hours During Exams',  'Reading rooms will remain open until 10:30 PM on weekdays starting next Monday.', 'COLLEGE', 5, 0, 4, DATE_SUB(NOW(), INTERVAL 4 DAY));

-- 12. EVENTS
INSERT INTO events (title, description, event_type, location, department_id, start_at, end_at, created_by) VALUES
('Spring Boot Full-Stack Workshop',   'Hands-on session covering JPA, JWT security, and deployment.', 'WORKSHOP', 'Seminar Hall A', 1, DATE_ADD(NOW(), INTERVAL 3 DAY), DATE_ADD(NOW(), INTERVAL 3 DAY), 2),
('DBMS Assignment Deadline',          'Submission closes at 11:59 PM on the portal.',                   'DEADLINE', 'Online Portal',  1, DATE_ADD(NOW(), INTERVAL 2 DAY), DATE_ADD(NOW(), INTERVAL 2 DAY), 2),
('Internal Assessment Examination',   'Midterm written exam for all 5th semester courses.',             'EXAM',     'Block A Halls',  NULL, DATE_ADD(NOW(), INTERVAL 10 DAY), DATE_ADD(NOW(), INTERVAL 12 DAY), 1),
('Tech & Innovation Club Hackathon',  '24-hour campus build challenge for student teams.',              'CLUB',     'Innovation Lab', 1, DATE_ADD(NOW(), INTERVAL 15 DAY), DATE_ADD(NOW(), INTERVAL 16 DAY), 2),
('Founder''s Day Campus Holiday',     'College offices and regular classes remain closed.',             'HOLIDAY',  'Campus-wide',    NULL, DATE_ADD(NOW(), INTERVAL 20 DAY), DATE_ADD(NOW(), INTERVAL 20 DAY), 1);

-- 13. RESOURCES
INSERT INTO resources (title, description, resource_type, subject_id, department_id, external_url, download_count, uploaded_by) VALUES
('Spring Boot Architecture Handbook', 'Beginner-friendly notes covering controllers, services, DTOs, and JPA.', 'NOTES',          1, 1, 'https://spring.io/guides', 48, 2),
('MySQL Normalization Cheat Sheet',   'Visual guide to 1NF, 2NF, 3NF with campus table examples.',              'STUDY_MATERIAL', 2, 1, 'https://dev.mysql.com/doc/', 63, 2),
('OWASP Top 10 Student Checklist',    'Quick reference for securing student web projects.',                     'PDF',            3, 4, 'https://owasp.org/www-project-top-ten/', 37, 3),
('Academic Calendar 2026–2027',       'Official exam dates, holidays, and semester milestones.',                'PDF',            NULL, 3, 'https://spring.io/projects/spring-boot', 112, 1),
('Lab 3 Practical Submission Guide',  'Formatting instructions and rubric for BCA501 demo day.',                'ASSIGNMENT_DOC', 1, 1, 'https://getbootstrap.com/docs/5.3/', 29, 2);

-- 14. SERVICE_BALANCES
INSERT INTO service_balances (student_user_id, title, description, amount, currency, status, due_date, reference_no) VALUES
(6, 'Duplicate Library Smart Card', 'Replacement fee configured by Central Library desk.', 150.00, 'INR', 'PENDING', DATE_ADD(CURDATE(), INTERVAL 10 DAY), 'CC-FEE-2026-101'),
(6, 'Hostel Room Key Replacement',  'Spare key issued for Block B-204.',                   200.00, 'INR', 'PAID',    DATE_SUB(CURDATE(), INTERVAL 15 DAY), 'CC-FEE-2026-084'),
(8, 'Lab Locker Key Deposit',       'Refundable key deposit for Electronics Lab 1.',       300.00, 'INR', 'PENDING', DATE_ADD(CURDATE(), INTERVAL 7 DAY),  'CC-FEE-2026-109');

-- 15. COMPLAINT_CATEGORIES (All 10 required categories)
INSERT INTO complaint_categories (id, name, description, default_priority, default_sla_hours, keywords, is_active) VALUES
(1,  'Academic',       'Grading, syllabus, classes, attendance, faculty feedback.',          'MEDIUM', 120, 'exam,marks,grade,syllabus,lecture,attendance,assignment,internal,teacher,subject', 1),
(2,  'Administration', 'Fee receipts, certificates, ID cards, scholarships, registrar.',     'MEDIUM', 96,  'certificate,bonafide,fee,receipt,scholarship,id card,office,registrar,transcript', 1),
(3,  'Infrastructure', 'Classrooms, projectors, fans, elevators, washrooms, water.',         'HIGH',   48,  'projector,classroom,fan,ac,chair,desk,washroom,elevator,water,leak,building,light', 1),
(4,  'Library',        'Book shortage, reading rooms, digital journals, fines.',             'LOW',    168, 'library,book,journal,reading room,fine,issue,return,ebook', 1),
(5,  'Hostel',         'Room repairs, mess food, laundry, water heater, curfew.',            'HIGH',   48,  'hostel,mess,food,room,geyser,water cooler,laundry,warden,bed,hygiene', 1),
(6,  'Laboratory',     'Lab equipment, PCs, software licenses, safety gear.',                'HIGH',   48,  'lab,laboratory,computer,pc,software,oscilloscope,apparatus,practical,hardware', 1),
(7,  'Transport',      'Campus buses, routes, delays, parking racks, passes.',               'MEDIUM', 72,  'bus,transport,route,driver,parking,bicycle,pass,shuttle,late', 1),
(8,  'Harassment',     'Ragging, bullying, discrimination, or misconduct (urgent).',         'URGENT', 24,  'harassment,ragging,bully,threat,abuse,unsafe,misconduct,stalk,assault,discriminat', 1),
(9,  'IT Support',     'Wi-Fi, LMS portal, college email, password, network.',               'HIGH',   48,  'wifi,internet,network,lms,portal,login,email,password,server,router', 1),
(10, 'Other',          'General campus suggestions or uncategorized concerns.',              'LOW',    168, 'other,general,suggestion,misc', 1);

-- 16. COMPLAINTS
INSERT INTO complaints (
    id, complaint_code, student_id, category_id, department_id, title, description,
    priority, suggested_category, suggested_priority, status, is_anonymous,
    is_escalated, escalation_reason, escalated_at, due_at, resolved_at, closed_at,
    resolution_summary, reopen_reason, reopen_count, created_at
) VALUES
(1, 'CC-2026-0001', 6, 3, 4,
    'Projector flickering continuously in Seminar Hall B',
    'During afternoon DBMS lectures the ceiling projector flickers and shuts down every 10 minutes.',
    'HIGH', 'Infrastructure', 'HIGH', 'IN_PROGRESS', 0,
    0, NULL, NULL, DATE_ADD(NOW(), INTERVAL 1 DAY), NULL, NULL, NULL, NULL, 0, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(2, 'CC-2026-0002', 7, 1, 1,
    'Internal assessment marks mismatch for DBMS',
    'Portal displays 14/25 while my checked answer script says 21/25. Kindly verify and correct.',
    'MEDIUM', 'Academic', 'MEDIUM', 'RESOLVED', 0,
    0, NULL, NULL, DATE_ADD(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), NULL,
    'Answer script verified with coordinator. Score updated from 14 to 21 in portal.', NULL, 0, DATE_SUB(NOW(), INTERVAL 6 DAY)),
(3, 'CC-2026-0003', 8, 5, 6,
    'Water cooler on Hostel Block C 3rd floor out of service',
    'Drinking water unit has not worked for four days; students must walk to Block B.',
    'HIGH', 'Hostel', 'HIGH', 'UNDER_REVIEW', 0,
    1, 'Exceeded 48-hour SLA without resolution.', DATE_SUB(NOW(), INTERVAL 6 HOUR),
    DATE_SUB(NOW(), INTERVAL 12 HOUR), NULL, NULL, NULL, NULL, 0, DATE_SUB(NOW(), INTERVAL 4 DAY)),
(4, 'CC-2026-0004', 9, 8, 3,
    'Evening verbal harassment near South Gate walkway',
    'Anonymous report: repeated inappropriate remarks near poorly lit South Gate corridor around 7:45 PM.',
    'URGENT', 'Harassment', 'URGENT', 'ASSIGNED', 1,
    0, NULL, NULL, DATE_ADD(NOW(), INTERVAL 18 HOUR), NULL, NULL, NULL, NULL, 0, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(5, 'CC-2026-0005', 10, 4, 5,
    'Shortage of Algorithms textbooks in Central Library',
    'Only two copies of CLRS are available for over 180 students before finals.',
    'LOW', 'Library', 'LOW', 'CLOSED', 0,
    0, NULL, NULL, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY),
    'Library placed 6 additional copies on reserve and activated e-book license.', NULL, 0, DATE_SUB(NOW(), INTERVAL 14 DAY)),
(6, 'CC-2026-0006', 6, 9, 4,
    'LMS login timeout inside Computer Lab 2',
    'Wi-Fi and LMS session keep dropping every 5 minutes during practical exams.',
    'HIGH', 'IT Support', 'HIGH', 'AWAITING_STUDENT_RESPONSE', 0,
    0, NULL, NULL, DATE_ADD(NOW(), INTERVAL 1 DAY), NULL, NULL, NULL, NULL, 0, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(7, 'CC-2026-0007', 6, 2, 3,
    'Bonafide certificate request pending over 5 days',
    'Submitted internship visa bonafide application last Monday with no status update.',
    'MEDIUM', 'Administration', 'MEDIUM', 'SUBMITTED', 0,
    0, NULL, NULL, DATE_ADD(NOW(), INTERVAL 3 DAY), NULL, NULL, NULL, NULL, 0, DATE_SUB(NOW(), INTERVAL 5 HOUR)),
(8, 'CC-2026-0008', 8, 7, 6,
    'Morning Route-4 campus bus arriving 20 minutes late',
    'For the past week Bus #4 reaches Central Stop late, causing students to miss first lecture.',
    'MEDIUM', 'Transport', 'MEDIUM', 'REOPENED', 0,
    0, NULL, NULL, DATE_ADD(NOW(), INTERVAL 2 DAY), NULL, NULL,
    'Driver advised to depart 10 minutes earlier.', 'Bus was late again on Wednesday and Thursday.', 1, DATE_SUB(NOW(), INTERVAL 8 DAY));

-- 17. COMPLAINT_ASSIGNMENTS
INSERT INTO complaint_assignments (complaint_id, department_id, teacher_id, assigned_by, assignment_notes, is_active, assigned_at) VALUES
(1, 4, 3, 1, 'Check HDMI splitter and projector power module.', 1, DATE_SUB(NOW(), INTERVAL 36 HOUR)),
(2, 1, 2, 1, 'Verify DBMS answer script against portal marks.',  1, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(3, 6, 5, 1, 'Coordinate cooler repair vendor for Block C.',    1, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(4, 3, 1, 1, 'Confidential urgent escalation.',                 1, DATE_SUB(NOW(), INTERVAL 20 HOUR)),
(5, 5, 4, 1, 'Increase reserve stock and e-book access.',       1, DATE_SUB(NOW(), INTERVAL 12 DAY)),
(6, 4, 3, 1, 'Check AP-LAB2-03 logs and request student seat #.', 1, DATE_SUB(NOW(), INTERVAL 30 HOUR)),
(8, 6, 5, 1, 'Review Route-4 dispatch logs after reopen.',      1, DATE_SUB(NOW(), INTERVAL 7 DAY));

-- 18. COMPLAINT_HISTORY
INSERT INTO complaint_history (complaint_id, changed_by, old_status, new_status, action_type, comment, is_internal, created_at) VALUES
(1, 6, NULL,          'SUBMITTED',    'CREATED',       'Complaint submitted by student.', 0, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(1, 1, 'SUBMITTED',   'ASSIGNED',     'ASSIGNED',      'Assigned to Campus IT & Infrastructure (Prof. Suresh Nair).', 0, DATE_SUB(NOW(), INTERVAL 36 HOUR)),
(1, 3, 'ASSIGNED',    'IN_PROGRESS',  'STATUS_CHANGE', 'HDMI splitter ordered; installation scheduled tomorrow morning.', 0, DATE_SUB(NOW(), INTERVAL 18 HOUR)),
(1, 3, 'IN_PROGRESS', 'IN_PROGRESS',  'INTERNAL_NOTE', 'Vendor quote #Q-4419 approved by maintenance lead.', 1, DATE_SUB(NOW(), INTERVAL 17 HOUR)),
(2, 7, NULL,          'SUBMITTED',    'CREATED',       'Complaint submitted by student.', 0, DATE_SUB(NOW(), INTERVAL 6 DAY)),
(2, 2, 'ASSIGNED',    'RESOLVED',     'STATUS_CHANGE', 'Marks corrected from 14/25 to 21/25 after verifying script.', 0, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(3, 8, NULL,          'SUBMITTED',    'CREATED',       'Complaint submitted by student.', 0, DATE_SUB(NOW(), INTERVAL 4 DAY)),
(3, 5, 'ASSIGNED',    'UNDER_REVIEW', 'STATUS_CHANGE', 'Compressor fault found; awaiting spare part delivery.', 0, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(3, NULL, 'UNDER_REVIEW', 'UNDER_REVIEW', 'ESCALATION','Auto-escalated after exceeding 48-hour SLA.', 1, DATE_SUB(NOW(), INTERVAL 6 HOUR)),
(4, 9, NULL,          'SUBMITTED',    'CREATED',       'Anonymous complaint submitted.', 0, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(4, 1, 'SUBMITTED',   'ASSIGNED',     'ASSIGNED',      'Assigned for confidential urgent review.', 0, DATE_SUB(NOW(), INTERVAL 20 HOUR)),
(5, 10, NULL,         'SUBMITTED',    'CREATED',       'Complaint submitted by student.', 0, DATE_SUB(NOW(), INTERVAL 14 DAY)),
(5, 4, 'ASSIGNED',    'RESOLVED',     'STATUS_CHANGE', '6 extra copies placed on reserve + e-book active.', 0, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(5, 10, 'RESOLVED',   'CLOSED',       'STATUS_CHANGE', 'Student rated resolution 5/5 and closed complaint.', 0, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(6, 6, NULL,          'SUBMITTED',    'CREATED',       'Complaint submitted by student.', 0, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(6, 3, 'IN_PROGRESS', 'AWAITING_STUDENT_RESPONSE', 'INFO_REQUEST', 'Please share which seat number and browser you used during the drop.', 0, DATE_SUB(NOW(), INTERVAL 14 HOUR)),
(7, 6, NULL,          'SUBMITTED',    'CREATED',       'Complaint submitted by student.', 0, DATE_SUB(NOW(), INTERVAL 5 HOUR)),
(8, 8, NULL,          'SUBMITTED',    'CREATED',       'Complaint submitted by student.', 0, DATE_SUB(NOW(), INTERVAL 8 DAY)),
(8, 8, 'RESOLVED',    'REOPENED',     'REOPENED',      'Bus was late again on Wednesday and Thursday.', 0, DATE_SUB(NOW(), INTERVAL 1 DAY));

-- 19. FEEDBACK
INSERT INTO feedback (complaint_id, student_id, rating, comment, created_at) VALUES
(5, 10, 5, 'Quick response from the library team — the e-book access helped our entire batch.', DATE_SUB(NOW(), INTERVAL 2 DAY));

-- 20. MESSAGES
INSERT INTO messages (sender_id, recipient_id, complaint_id, subject, body, is_read, created_at) VALUES
(3, 6, 1, 'Seminar Hall B Projector', 'Hi Aarav, does the flicker happen on both HDMI and VGA cables?', 1, DATE_SUB(NOW(), INTERVAL 22 HOUR)),
(6, 3, 1, 'Re: Seminar Hall B Projector', 'Mainly on HDMI when newer laptops connect, sir.', 1, DATE_SUB(NOW(), INTERVAL 20 HOUR)),
(3, 6, 6, 'Lab 2 LMS Timeout', 'Could you confirm which seat row lost Wi-Fi during the practical?', 0, DATE_SUB(NOW(), INTERVAL 14 HOUR)),
(2, 6, NULL, 'BCA501 Project Demo', 'Reminder: please push your ER diagram before next Wednesday''s review.', 0, DATE_SUB(NOW(), INTERVAL 9 HOUR));

-- 21. NOTIFICATIONS
INSERT INTO notifications (user_id, title, message, type, related_entity_type, related_entity_id, is_read, created_at) VALUES
(6, 'Action Needed on CC-2026-0006', 'Prof. Suresh Nair requested more details about your Lab 2 Wi-Fi issue.', 'COMPLAINT', 'COMPLAINT', 6, 0, DATE_SUB(NOW(), INTERVAL 14 HOUR)),
(6, 'Complaint In Progress', 'CC-2026-0001 moved to In Progress. HDMI splitter ordered.', 'COMPLAINT', 'COMPLAINT', 1, 0, DATE_SUB(NOW(), INTERVAL 18 HOUR)),
(6, 'Exam Timetable Published', 'December/May examination timetable is now available under Resources.', 'ANNOUNCEMENT', 'ANNOUNCEMENT', 1, 0, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(6, 'Upcoming Assignment Deadline', 'DBMS ER Diagram assignment is due in 2 days.', 'TASK', 'ASSIGNMENT', 2, 0, DATE_SUB(NOW(), INTERVAL 4 HOUR)),
(7, 'Complaint Resolved', 'CC-2026-0002 is resolved. Please share feedback to close it.', 'COMPLAINT', 'COMPLAINT', 2, 0, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(5, 'SLA Escalation Alert', 'CC-2026-0003 exceeded its 48-hour SLA deadline.', 'ESCALATION', 'COMPLAINT', 3, 0, DATE_SUB(NOW(), INTERVAL 6 HOUR)),
(1, 'Urgent Anonymous Report', 'Harassment report CC-2026-0004 requires confidential review.', 'ESCALATION', 'COMPLAINT', 4, 0, DATE_SUB(NOW(), INTERVAL 20 HOUR));

-- 22. AUDIT_LOGS
INSERT INTO audit_logs (actor_user_id, action, entity_type, entity_id, ip_address, details, created_at) VALUES
(1, 'SYSTEM_SEED',       'DATABASE',  NULL, '127.0.0.1', 'CampusCare 25-table schema and sample data initialized.', DATE_SUB(NOW(), INTERVAL 14 DAY)),
(1, 'ASSIGN_COMPLAINT',  'COMPLAINT', 1,    '127.0.0.1', 'Assigned CC-2026-0001 to Campus IT (Prof. Suresh Nair).', DATE_SUB(NOW(), INTERVAL 36 HOUR)),
(1, 'ASSIGN_COMPLAINT',  'COMPLAINT', 4,    '127.0.0.1', 'Confidential harassment case CC-2026-0004 assigned.', DATE_SUB(NOW(), INTERVAL 20 HOUR)),
(2, 'RESOLVE_COMPLAINT', 'COMPLAINT', 2,    '127.0.0.1', 'Marked CC-2026-0002 RESOLVED after marks correction.', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(NULL, 'AUTO_ESCALATION','COMPLAINT', 3,    '127.0.0.1', 'CC-2026-0003 auto-escalated after exceeding 48h SLA.', DATE_SUB(NOW(), INTERVAL 6 HOUR));

-- 23. SYSTEM_SETTINGS
INSERT INTO system_settings (setting_key, setting_value, description, updated_by) VALUES
('college_name',            'CampusCare University',  'Institution name shown across portal and exports.', 1),
('allowed_email_domain',    'campuscare.edu',         'Allowed domain for student self-registration.', 1),
('sla_hours_low',           '168',                    'Resolution target (hours) for LOW priority.', 1),
('sla_hours_medium',        '120',                    'Resolution target (hours) for MEDIUM priority.', 1),
('sla_hours_high',          '48',                     'Resolution target (hours) for HIGH priority.', 1),
('sla_hours_urgent',        '24',                     'Resolution target (hours) for URGENT priority.', 1),
('max_upload_size_mb',      '5',                      'Max attachment upload size in MB.', 1),
('auto_escalation_enabled', 'true',                   'Enable scheduled overdue complaint escalation.', 1),
('smart_triage_enabled',    'true',                   'Enable local keyword-based category & priority hints.', 1);

-- 24. DASHBOARD_PREFERENCES (Sample Student customization)
INSERT INTO dashboard_preferences (user_id, widget_order, hidden_widgets, shortcuts_json) VALUES
(6, '["overview","complaints","academics","tasks","announcements","events","resources","messages","directory","support","profile","balances"]',
    '[]',
    '[{"label":"Submit Complaint","href":"submit-complaint.html","icon":"file-plus-2"},{"label":"My Academics","href":"portal.html?view=academics","icon":"book-open"},{"label":"Events Calendar","href":"portal.html?view=calendar","icon":"calendar"}]');
