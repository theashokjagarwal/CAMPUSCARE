package com.campuscare.service;

import com.campuscare.dto.AdminDtos.*;
import com.campuscare.dto.AuthDtos.UserSummaryDto;
import com.campuscare.entity.*;
import com.campuscare.exception.BadRequestException;
import com.campuscare.exception.ResourceNotFoundException;
import com.campuscare.repository.*;
import com.campuscare.security.UserPrincipal;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminService {

    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final DepartmentRepository deptRepo;
    private final CourseRepository courseRepo;
    private final StudentProfileRepository studentRepo;
    private final FacultyProfileRepository facultyRepo;
    private final ComplaintCategoryRepository catRepo;
    private final ComplaintRepository complaintRepo;
    private final FeedbackRepository feedbackRepo;
    private final AuditLogRepository auditRepo;
    private final SystemSettingRepository settingRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;
    private final AuditService auditService;

    public AdminService(
            UserRepository userRepo, RoleRepository roleRepo, DepartmentRepository deptRepo,
            CourseRepository courseRepo, StudentProfileRepository studentRepo,
            FacultyProfileRepository facultyRepo, ComplaintCategoryRepository catRepo,
            ComplaintRepository complaintRepo, FeedbackRepository feedbackRepo,
            AuditLogRepository auditRepo, SystemSettingRepository settingRepo,
            PasswordEncoder passwordEncoder, AuthService authService, AuditService auditService) {
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.deptRepo = deptRepo;
        this.courseRepo = courseRepo;
        this.studentRepo = studentRepo;
        this.facultyRepo = facultyRepo;
        this.catRepo = catRepo;
        this.complaintRepo = complaintRepo;
        this.feedbackRepo = feedbackRepo;
        this.auditRepo = auditRepo;
        this.settingRepo = settingRepo;
        this.passwordEncoder = passwordEncoder;
        this.authService = authService;
        this.auditService = auditService;
    }

    public List<UserSummaryDto> listUsers(String role) {
        List<User> users = (role == null || role.isBlank())
                ? userRepo.findAll()
                : userRepo.findByRoleNameOrderByFullNameAsc(role.toUpperCase());
        return users.stream().map(authService::toSummaryDto).toList();
    }

    @Transactional
    public UserSummaryDto createUser(CreateUserRequest req, UserPrincipal actor) {
        String email = req.email().trim().toLowerCase();
        if (userRepo.existsByEmailIgnoreCase(email)) {
            throw new BadRequestException("Email is already registered.");
        }
        String roleName = req.role().toUpperCase().startsWith("ROLE_") ? req.role().toUpperCase() : "ROLE_" + req.role().toUpperCase();
        Role role = roleRepo.findByName(roleName).orElseThrow(() -> new BadRequestException("Invalid role: " + req.role()));

        User u = new User();
        u.setFullName(req.fullName().trim());
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(req.password()));
        u.setRole(role);
        u.setPhone(req.phone());
        u.setIsActive(true);
        if (req.departmentId() != null) u.setDepartment(deptRepo.findById(req.departmentId()).orElse(null));
        u = userRepo.save(u);

        if ("ROLE_STUDENT".equals(roleName) && req.registerNumber() != null && !req.registerNumber().isBlank()) {
            StudentProfile sp = new StudentProfile();
            sp.setUser(u);
            sp.setRegisterNumber(req.registerNumber().trim().toUpperCase());
            sp.setSemester(req.semester() != null ? req.semester() : "1st Semester");
            if (req.courseId() != null) sp.setCourse(courseRepo.findById(req.courseId()).orElse(null));
            studentRepo.save(sp);
        } else if ("ROLE_TEACHER".equals(roleName) && req.employeeId() != null && !req.employeeId().isBlank()) {
            FacultyProfile fp = new FacultyProfile();
            fp.setUser(u);
            fp.setEmployeeId(req.employeeId().trim().toUpperCase());
            fp.setDesignation(req.designation() != null ? req.designation() : "Assistant Professor");
            facultyRepo.save(fp);
        }

        User admin = userRepo.findById(actor.getId()).orElse(null);
        auditService.log(admin, "CREATE_USER", "USER", u.getId(), "Created " + roleName + " " + email);
        return authService.toSummaryDto(u);
    }

    @Transactional
    public UserSummaryDto updateUser(Long id, UpdateUserRequest req, UserPrincipal actor) {
        User u = userRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found."));
        u.setFullName(req.fullName().trim());
        u.setPhone(req.phone());
        if (req.isActive() != null) u.setIsActive(req.isActive());
        if (req.departmentId() != null) u.setDepartment(deptRepo.findById(req.departmentId()).orElse(null));
        if (req.role() != null && !req.role().isBlank()) {
            String roleName = req.role().toUpperCase().startsWith("ROLE_") ? req.role().toUpperCase() : "ROLE_" + req.role().toUpperCase();
            u.setRole(roleRepo.findByName(roleName).orElseThrow(() -> new BadRequestException("Invalid role.")));
        }
        userRepo.save(u);
        User admin = userRepo.findById(actor.getId()).orElse(null);
        auditService.log(admin, "UPDATE_USER", "USER", u.getId(), "Updated user " + u.getEmail());
        return authService.toSummaryDto(u);
    }

    public List<Department> listDepartments() { return deptRepo.findAll(); }

    @Transactional
    public Department saveDepartment(Long id, DepartmentRequest req, UserPrincipal actor) {
        Department d = id == null ? new Department() : deptRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found."));
        d.setCode(req.code().trim().toUpperCase());
        d.setName(req.name().trim());
        d.setDescription(req.description());
        d.setEmail(req.email());
        d.setPhone(req.phone());
        d.setBuilding(req.building());
        d.setHeadUserId(req.headUserId());
        if (req.isActive() != null) d.setIsActive(req.isActive());
        d = deptRepo.save(d);
        User admin = userRepo.findById(actor.getId()).orElse(null);
        auditService.log(admin, id == null ? "CREATE_DEPT" : "UPDATE_DEPT", "DEPARTMENT", d.getId(), d.getName());
        return d;
    }

    public List<ComplaintCategory> listCategories() { return catRepo.findAll(); }

    @Transactional
    public ComplaintCategory saveCategory(Long id, CategoryRequest req, UserPrincipal actor) {
        ComplaintCategory c = id == null ? new ComplaintCategory() : catRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found."));
        c.setName(req.name().trim());
        c.setDescription(req.description());
        if (req.defaultPriority() != null) c.setDefaultPriority(req.defaultPriority().toUpperCase());
        if (req.defaultSlaHours() != null) c.setDefaultSlaHours(req.defaultSlaHours());
        c.setKeywords(req.keywords());
        if (req.isActive() != null) c.setIsActive(req.isActive());
        c = catRepo.save(c);
        User admin = userRepo.findById(actor.getId()).orElse(null);
        auditService.log(admin, id == null ? "CREATE_CATEGORY" : "UPDATE_CATEGORY", "CATEGORY", c.getId(), c.getName());
        return c;
    }

    public Map<String, Object> getAnalytics() {
        List<Complaint> all = complaintRepo.findAllByOrderByCreatedAtDesc();
        Map<String, Long> byCategory = all.stream().collect(Collectors.groupingBy(c -> c.getCategory().getName(), LinkedHashMap::new, Collectors.counting()));
        Map<String, Long> byPriority = all.stream().collect(Collectors.groupingBy(Complaint::getPriority, LinkedHashMap::new, Collectors.counting()));
        Map<String, Long> byStatus = all.stream().collect(Collectors.groupingBy(Complaint::getStatus, LinkedHashMap::new, Collectors.counting()));
        Map<String, Long> byDept = all.stream().collect(Collectors.groupingBy(
                c -> c.getDepartment() != null ? c.getDepartment().getName() : "Unassigned", LinkedHashMap::new, Collectors.counting()));

        DateTimeFormatter ym = DateTimeFormatter.ofPattern("MMM yyyy").withZone(ZoneId.systemDefault());
        Map<String, Long> byMonth = new LinkedHashMap<>();
        all.stream().sorted(Comparator.comparing(Complaint::getCreatedAt)).forEach(c -> {
            String key = ym.format(c.getCreatedAt());
            byMonth.merge(key, 1L, Long::sum);
        });

        double avgHours = all.stream()
                .filter(c -> c.getResolvedAt() != null && c.getCreatedAt() != null)
                .mapToLong(c -> Duration.between(c.getCreatedAt(), c.getResolvedAt()).toHours())
                .average().orElse(0.0);

        List<Feedback> feedbacks = feedbackRepo.findAll();
        double avgRating = feedbacks.stream().mapToInt(Feedback::getRating).average().orElse(0.0);
        long overdueCount = all.stream()
                .filter(c -> c.getDueAt() != null && c.getDueAt().isBefore(Instant.now())
                        && !Set.of("RESOLVED", "CLOSED", "REJECTED").contains(c.getStatus()))
                .count();

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("totalStudents", userRepo.countByRoleName("ROLE_STUDENT"));
        out.put("totalTeachers", userRepo.countByRoleName("ROLE_TEACHER"));
        out.put("totalDepartments", deptRepo.count());
        out.put("totalComplaints", (long) all.size());
        out.put("pendingComplaints", all.stream().filter(c -> Set.of("SUBMITTED", "ASSIGNED", "UNDER_REVIEW", "REOPENED").contains(c.getStatus())).count());
        out.put("inProgressComplaints", all.stream().filter(c -> Set.of("IN_PROGRESS", "AWAITING_STUDENT_RESPONSE").contains(c.getStatus())).count());
        out.put("resolvedComplaints", all.stream().filter(c -> Set.of("RESOLVED", "CLOSED").contains(c.getStatus())).count());
        out.put("overdueComplaints", overdueCount);
        out.put("avgResolutionHours", Math.round(avgHours * 10.0) / 10.0);
        out.put("satisfactionRate", feedbacks.isEmpty() ? 0 : Math.round((avgRating / 5.0) * 100.0));
        out.put("avgRating", Math.round(avgRating * 10.0) / 10.0);
        out.put("byCategory", byCategory);
        out.put("byPriority", byPriority);
        out.put("byStatus", byStatus);
        out.put("byDepartment", byDept);
        out.put("byMonth", byMonth);
        return out;
    }

    public byte[] exportCsv() {
        StringBuilder sb = new StringBuilder();
        sb.append("Code,Title,Category,Department,Priority,Status,Anonymous,Escalated,CreatedAt,ResolvedAt\n");
        for (Complaint c : complaintRepo.findAllByOrderByCreatedAtDesc()) {
            sb.append(csv(c.getComplaintCode())).append(',')
              .append(csv(c.getTitle())).append(',')
              .append(csv(c.getCategory().getName())).append(',')
              .append(csv(c.getDepartment() != null ? c.getDepartment().getName() : "Unassigned")).append(',')
              .append(csv(c.getPriority())).append(',')
              .append(csv(c.getStatus())).append(',')
              .append(c.getIsAnonymous()).append(',')
              .append(c.getIsEscalated()).append(',')
              .append(csv(String.valueOf(c.getCreatedAt()))).append(',')
              .append(csv(c.getResolvedAt() != null ? String.valueOf(c.getResolvedAt()) : ""))
              .append('\n');
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    public byte[] exportPdf() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4.rotate(), 32, 32, 32, 32);
        PdfWriter.getInstance(doc, out);
        doc.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, new Color(21, 31, 64));
        Font subFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.GRAY);
        doc.add(new Paragraph("CampusCare — Grievance Management Report", titleFont));
        doc.add(new Paragraph("Generated: " + Instant.now().toString(), subFont));
        doc.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(7);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1.4f, 3.2f, 1.4f, 1.8f, 1.0f, 1.6f, 1.0f});
        Font hdr = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
        for (String h : List.of("Ticket ID", "Title", "Category", "Department", "Priority", "Status", "Escalated")) {
            var cell = new com.lowagie.text.pdf.PdfPCell(new Phrase(h, hdr));
            cell.setBackgroundColor(new Color(21, 31, 64));
            cell.setPadding(6);
            table.addCell(cell);
        }
        Font rowFont = FontFactory.getFont(FontFactory.HELVETICA, 8.5f, Color.DARK_GRAY);
        for (Complaint c : complaintRepo.findAllByOrderByCreatedAtDesc()) {
            table.addCell(new Phrase(c.getComplaintCode(), rowFont));
            table.addCell(new Phrase(c.getTitle(), rowFont));
            table.addCell(new Phrase(c.getCategory().getName(), rowFont));
            table.addCell(new Phrase(c.getDepartment() != null ? c.getDepartment().getName() : "Unassigned", rowFont));
            table.addCell(new Phrase(c.getPriority(), rowFont));
            table.addCell(new Phrase(c.getStatus().replace('_', ' '), rowFont));
            table.addCell(new Phrase(Boolean.TRUE.equals(c.getIsEscalated()) ? "Yes" : "No", rowFont));
        }
        doc.add(table);
        doc.close();
        return out.toByteArray();
    }

    public List<AuditLog> getAuditLogs() { return auditRepo.findTop200ByOrderByCreatedAtDesc(); }
    public List<SystemSetting> getSettings() { return settingRepo.findAll(); }

    @Transactional
    public SystemSetting updateSetting(String key, String value, UserPrincipal actor) {
        SystemSetting s = settingRepo.findBySettingKey(key)
                .orElseThrow(() -> new ResourceNotFoundException("Setting not found: " + key));
        s.setSettingValue(value);
        s.setUpdatedBy(actor.getId());
        s = settingRepo.save(s);
        User admin = userRepo.findById(actor.getId()).orElse(null);
        auditService.log(admin, "UPDATE_SETTING", "SETTING", s.getId(), key + " = " + value);
        return s;
    }

    private String csv(String v) {
        if (v == null) return "\"\"";
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }
}
