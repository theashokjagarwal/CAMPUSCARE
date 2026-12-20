# CampusCare — REST API Documentation

**Base URL:** `http://localhost:8080/api`  
**Auth Header:** `Authorization: Bearer <JWT_TOKEN>` (returned by `/api/auth/login` or `/api/auth/register`)

---

## Public & Authentication
| Method | Endpoint | Auth | Description |
|---|---|---|---|
| `GET` | `/public/metadata` | Public | Active departments, courses, and complaint categories |
| `POST` | `/auth/login` | Public | Authenticate email + password → returns JWT + user profile |
| `POST` | `/auth/register` | Public | Student self-registration (`@campuscare.edu`) |
| `GET` | `/auth/me` | Any | Current authenticated user profile |
| `PUT` | `/auth/profile` | Any | Update name, phone, or semester |
| `POST` | `/auth/change-password` | Any | Change password (verifies current BCrypt hash) |

## Dashboards
| Method | Endpoint | Role | Description |
|---|---|---|---|
| `GET` | `/dashboard/student` | `STUDENT` | All 12 student widget datasets + preferences |
| `GET` | `/dashboard/teacher` | `TEACHER` / `ADMIN` | Faculty KPIs, assigned tickets, events, notices, tasks |
| `GET` | `/dashboard/admin` | `ADMIN` | Master KPIs + chart breakdowns + recent complaints |

## Complaints & Grievance Lifecycle
| Method | Endpoint | Role | Description |
|---|---|---|---|
| `POST` | `/complaints/triage` | Any | Local keyword category/priority suggestion + duplicate check |
| `POST` | `/complaints` | Any | Submit complaint (generates `CC-YYYY-NNNN` ticket ID) |
| `GET` | `/complaints?scope=&status=&priority=&q=` | Scoped | Role-scoped list (student=own, teacher=assigned/dept, admin=all) |
| `GET` | `/complaints/{id}` | Scoped | Full details, attachments, history (internal notes hidden from students) |
| `POST` | `/complaints/{id}/assign` | `ADMIN`/`TEACHER` | Assign or forward complaint to department/teacher |
| `PATCH` | `/complaints/{id}/status` | Scoped | Update status, add public remark or private internal note |
| `POST` | `/complaints/{id}/reopen` | Owner/Admin | Reopen RESOLVED or CLOSED complaint with reason |
| `POST` | `/complaints/{id}/feedback` | Owner | Rate 1–5 stars & close resolved complaint |
| `POST` | `/complaints/{id}/escalate` | `ADMIN` | Manually escalate ticket to URGENT |
| `POST` | `/complaints/{id}/attachments` | Scoped | Multipart file upload (PDF/image/DOC, max 5 MB, UUID name) |
| `GET` | `/complaints/attachments/{attachmentId}` | Scoped | Authorized file download |

## Campus Life Modules
| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/campus/academics` | Enrolled subjects, progress, attendance & coursework assignments |
| `GET/POST/PUT/DELETE` | `/campus/tasks` | Personal & assignment tasks CRUD |
| `GET/POST` | `/campus/announcements` | Searchable notices (staff can create) |
| `GET/POST` | `/campus/events` | Events & calendar data (staff can create) |
| `GET/POST` | `/campus/resources` | Study materials & links (staff can create) |
| `GET` | `/campus/directory` | Searchable faculty, departments & staff |
| `GET/POST` + `PATCH /{id}/read` | `/campus/messages` | Two-way messages & read receipts |
| `GET` + `PATCH /{id}/read` + `POST /read-all` | `/campus/notifications` | In-app notifications & unread counts |
| `GET` | `/campus/unread-counts` | Badge counts for topbar bell & messages |
| `GET/POST` | `/campus/balances` | Optional college-configured service balances |
| `GET/PUT` | `/campus/preferences` | MySQL-persisted widget order, hidden widgets & sidebar shortcuts |
| `GET` | `/campus/search?q=` | Permission-scoped global search |
| `GET` | `/campus/activity` | Centralized activity feed |

## Administration (`ROLE_ADMIN` Only)
| Method | Endpoint | Description |
|---|---|---|
| `GET/POST/PUT` | `/admin/users` | Manage students, teachers, admins, roles & active state |
| `GET/POST/PUT` | `/admin/departments` | Department CRUD |
| `GET/POST/PUT` | `/admin/categories` | Complaint category & SLA defaults CRUD |
| `GET` | `/admin/analytics` | Full Chart.js aggregates & avg resolution time |
| `GET` | `/admin/reports/csv` | Download CSV complaint report |
| `GET` | `/admin/reports/pdf` | Download formatted PDF complaint report (OpenPDF) |
| `GET` | `/admin/audit-logs` | Latest 200 security & system audit events |
| `GET/PUT` | `/admin/settings` | Read/update system configuration |
