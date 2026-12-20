package com.campuscare.service;

import com.campuscare.dto.ComplaintDtos.*;
import com.campuscare.entity.*;
import com.campuscare.exception.BadRequestException;
import com.campuscare.exception.ForbiddenException;
import com.campuscare.exception.ResourceNotFoundException;
import com.campuscare.repository.*;
import com.campuscare.security.UserPrincipal;
import com.campuscare.util.FileValidationUtil;
import com.campuscare.util.SmartTriageUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.Instant;
import java.time.Year;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ComplaintService {

    private static final Set<String> VALID_PRIORITIES = Set.of("LOW", "MEDIUM", "HIGH", "URGENT");
    private static final Set<String> VALID_STATUSES = Set.of(
            "SUBMITTED", "ASSIGNED", "UNDER_REVIEW", "IN_PROGRESS",
            "AWAITING_STUDENT_RESPONSE", "RESOLVED", "CLOSED", "REOPENED", "REJECTED"
    );

    private final ComplaintRepository complaintRepo;
    private final ComplaintCategoryRepository categoryRepo;
    private final DepartmentRepository deptRepo;
    private final UserRepository userRepo;
    private final StudentProfileRepository studentProfileRepo;
    private final ComplaintAssignmentRepository assignRepo;
    private final ComplaintHistoryRepository historyRepo;
    private final ComplaintAttachmentRepository attachRepo;
    private final FeedbackRepository feedbackRepo;
    private final SystemSettingRepository settingRepo;
    private final NotificationService notificationService;
    private final AuditService auditService;
    private final String uploadDir;

    public ComplaintService(
            ComplaintRepository complaintRepo,
            ComplaintCategoryRepository categoryRepo,
            DepartmentRepository deptRepo,
            UserRepository userRepo,
            StudentProfileRepository studentProfileRepo,
            ComplaintAssignmentRepository assignRepo,
            ComplaintHistoryRepository historyRepo,
            ComplaintAttachmentRepository attachRepo,
            FeedbackRepository feedbackRepo,
            SystemSettingRepository settingRepo,
            NotificationService notificationService,
            AuditService auditService,
            @Value("${campuscare.upload.dir:./uploads}") String uploadDir) {
        this.complaintRepo = complaintRepo;
        this.categoryRepo = categoryRepo;
        this.deptRepo = deptRepo;
        this.userRepo = userRepo;
        this.studentProfileRepo = studentProfileRepo;
        this.assignRepo = assignRepo;
        this.historyRepo = historyRepo;
        this.attachRepo = attachRepo;
        this.feedbackRepo = feedbackRepo;
        this.settingRepo = settingRepo;
        this.notificationService = notificationService;
        this.auditService = auditService;
        this.uploadDir = uploadDir;
    }

    /**
     * Local AI-assisted category suggestion, priority recommendation, and duplicate check.
     */
    public TriageResponse triageHint(TriageRequest req) {
        String combined = (req.title() == null ? "" : req.title()) + " " + (req.description() == null ? "" : req.description());
        List<ComplaintCategory> cats = categoryRepo.findByIsActiveTrueOrderByNameAsc();
        String suggestedCatName = SmartTriageUtil.suggestCategory(combined, cats);
        String defaultPrio = cats.stream()
                .filter(c -> c.getName().equalsIgnoreCase(suggestedCatName))
                .map(ComplaintCategory::getDefaultPriority)
                .findFirst().orElse("MEDIUM");
        String suggestedPrio = SmartTriageUtil.suggestPriority(combined, defaultPrio);

        List<DuplicateMatchDto> matches = complaintRepo.findAllByOrderByCreatedAtDesc().stream()
                .filter(c -> !Set.of("CLOSED", "REJECTED").contains(c.getStatus()))
                .map(c -> new DuplicateMatchDto(
                        c.getId(), c.getComplaintCode(), c.getTitle(), c.getStatus(),
                        Math.round(SmartTriageUtil.similarity(combined, c.getTitle() + " " + c.getDescription()) * 100.0) / 100.0
                ))
                .filter(m -> m.similarity() >= 0.28)
                .sorted(Comparator.comparingDouble(DuplicateMatchDto::similarity).reversed())
                .limit(3)
                .toList();

        return new TriageResponse(suggestedCatName, suggestedPrio, matches);
    }

    @Transactional
    public ComplaintDto createComplaint(UserPrincipal actor, CreateComplaintRequest req) {
        User student = userRepo.findById(actor.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        ComplaintCategory cat = categoryRepo.findById(req.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Selected category not found."));

        String combined = req.title() + " " + req.description();
        List<ComplaintCategory> allCats = categoryRepo.findByIsActiveTrueOrderByNameAsc();
        String suggestedCat = SmartTriageUtil.suggestCategory(combined, allCats);
        String suggestedPrio = SmartTriageUtil.suggestPriority(combined, cat.getDefaultPriority());

        String priority = req.priority() != null && VALID_PRIORITIES.contains(req.priority().toUpperCase())
                ? req.priority().toUpperCase() : cat.getDefaultPriority();

        Complaint c = new Complaint();
        c.setComplaintCode(generateCode());
        c.setStudent(student);
        c.setCategory(cat);
        if (req.departmentId() != null) {
            c.setDepartment(deptRepo.findById(req.departmentId()).orElse(null));
        }
        c.setTitle(req.title().trim());
        c.setDescription(req.description().trim());
        c.setPriority(priority);
        c.setSuggestedCategory(suggestedCat);
        c.setSuggestedPriority(suggestedPrio);
        c.setStatus("SUBMITTED");
        c.setIsAnonymous(Boolean.TRUE.equals(req.isAnonymous()));
        c.setDueAt(Instant.now().plus(Duration.ofHours(getSlaHours(priority, cat.getDefaultSlaHours()))));
        c = complaintRepo.save(c);

        addHistory(c.getId(), student, null, "SUBMITTED", "CREATED",
                c.getIsAnonymous() ? "Anonymous complaint submitted." : "Complaint submitted by student.", false);

        // Notify admins about new submission (urgent ones highlighted)
        final Complaint saved = c;
        userRepo.findByRoleNameOrderByFullNameAsc("ROLE_ADMIN").forEach(admin ->
                notificationService.notifyUser(
                        admin.getId(),
                        ("URGENT".equals(saved.getPriority()) ? "Urgent Complaint: " : "New Complaint: ") + saved.getComplaintCode(),
                        saved.getTitle(),
                        "URGENT".equals(saved.getPriority()) ? "ESCALATION" : "COMPLAINT",
                        "COMPLAINT", saved.getId()
                ));

        auditService.log(student, "CREATE_COMPLAINT", "COMPLAINT", c.getId(),
                "Submitted " + c.getComplaintCode() + (c.getIsAnonymous() ? " (anonymous)" : ""));
        return toDto(c, actor, true);
    }

    public List<ComplaintDto> listForUser(UserPrincipal actor, String scope, String status, String priority, String search) {
        List<Complaint> list;
        String role = actor.getRoleName();

        if ("ROLE_ADMIN".equals(role)) {
            list = complaintRepo.findAllByOrderByCreatedAtDesc();
        } else if ("ROLE_TEACHER".equals(role)) {
            if ("department".equalsIgnoreCase(scope) && actor.getDepartmentId() != null) {
                list = complaintRepo.findByDepartmentIdOrderByCreatedAtDesc(actor.getDepartmentId());
            } else {
                Set<Long> assignedIds = assignRepo.findByTeacherIdAndIsActiveTrueOrderByAssignedAtDesc(actor.getId())
                        .stream().map(a -> a.getComplaint().getId()).collect(Collectors.toSet());
                list = complaintRepo.findAllByOrderByCreatedAtDesc().stream()
                        .filter(c -> assignedIds.contains(c.getId()))
                        .toList();
            }
        } else {
            list = complaintRepo.findByStudentIdOrderByCreatedAtDesc(actor.getId());
        }

        return list.stream()
                .filter(c -> status == null || status.isBlank() || c.getStatus().equalsIgnoreCase(status))
                .filter(c -> priority == null || priority.isBlank() || c.getPriority().equalsIgnoreCase(priority))
                .filter(c -> {
                    if (search == null || search.isBlank()) return true;
                    String q = search.toLowerCase(Locale.ROOT);
                    return c.getComplaintCode().toLowerCase().contains(q)
                            || c.getTitle().toLowerCase().contains(q)
                            || c.getCategory().getName().toLowerCase().contains(q);
                })
                .map(c -> toDto(c, actor, false))
                .toList();
    }

    public ComplaintDto getDetail(Long id, UserPrincipal actor) {
        Complaint c = findAccessible(id, actor);
        if ("ROLE_ADMIN".equals(actor.getRoleName()) && Boolean.TRUE.equals(c.getIsAnonymous())) {
            User admin = userRepo.findById(actor.getId()).orElse(null);
            auditService.log(admin, "VIEW_ANONYMOUS_COMPLAINT", "COMPLAINT", c.getId(),
                    "Authorized admin viewed anonymous complaint " + c.getComplaintCode());
        }
        return toDto(c, actor, true);
    }

    @Transactional
    public ComplaintDto assignComplaint(Long id, AssignRequest req, UserPrincipal actor) {
        if (!"ROLE_ADMIN".equals(actor.getRoleName()) && !"ROLE_TEACHER".equals(actor.getRoleName())) {
            throw new ForbiddenException("Only admins or authorized faculty can assign/forward complaints.");
        }
        Complaint c = findAccessible(id, actor);
        User admin = userRepo.findById(actor.getId()).orElseThrow();
        Department dept = deptRepo.findById(req.departmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found."));
        User teacher = req.teacherId() != null ? userRepo.findById(req.teacherId()).orElse(null) : null;

        // Deactivate previous active assignments
        assignRepo.findByComplaintIdAndIsActiveTrue(c.getId()).forEach(prev -> {
            prev.setIsActive(false);
            prev.setUnassignedAt(Instant.now());
            assignRepo.save(prev);
        });

        ComplaintAssignment a = new ComplaintAssignment();
        a.setComplaint(c);
        a.setDepartment(dept);
        a.setTeacher(teacher);
        a.setAssignedBy(admin);
        a.setAssignmentNotes(req.notes());
        a.setIsActive(true);
        assignRepo.save(a);

        String oldStatus = c.getStatus();
        c.setDepartment(dept);
        if ("SUBMITTED".equals(c.getStatus()) || "REOPENED".equals(c.getStatus())) {
            c.setStatus("ASSIGNED");
        }
        complaintRepo.save(c);

        String comment = ("ROLE_TEACHER".equals(actor.getRoleName()) ? "Forwarded to " : "Assigned to ")
                + dept.getName() + (teacher != null ? " (" + teacher.getFullName() + ")" : "")
                + (req.notes() != null && !req.notes().isBlank() ? " — " + req.notes() : "");
        addHistory(c.getId(), admin, oldStatus, c.getStatus(), "ASSIGNED", comment, false);

        if (teacher != null) {
            notificationService.notifyUser(teacher.getId(), "Complaint Assigned: " + c.getComplaintCode(),
                    c.getTitle(), "COMPLAINT", "COMPLAINT", c.getId());
        }
        notificationService.notifyUser(c.getStudent().getId(), "Update on " + c.getComplaintCode(),
                "Your complaint has been routed to " + dept.getName() + ".", "COMPLAINT", "COMPLAINT", c.getId());

        auditService.log(admin, "ASSIGN_COMPLAINT", "COMPLAINT", c.getId(), comment);
        return toDto(c, actor, true);
    }

    @Transactional
    public ComplaintDto updateStatus(Long id, StatusUpdateRequest req, UserPrincipal actor) {
        Complaint c = findAccessible(id, actor);
        User user = userRepo.findById(actor.getId()).orElseThrow();
        String newStatus = req.status().toUpperCase();
        if (!VALID_STATUSES.contains(newStatus)) {
            throw new BadRequestException("Invalid complaint status: " + req.status());
        }
        boolean isStudent = "ROLE_STUDENT".equals(actor.getRoleName());
        boolean internal = Boolean.TRUE.equals(req.isInternal()) && !isStudent;

        // Students may only reply when awaiting student response or close resolved tickets
        if (isStudent && !Set.of("IN_PROGRESS", "CLOSED").contains(newStatus)) {
            throw new ForbiddenException("Students cannot set complaint status to " + newStatus);
        }

        String oldStatus = c.getStatus();
        if (!internal) {
            c.setStatus(newStatus);
            if ("RESOLVED".equals(newStatus)) {
                c.setResolvedAt(Instant.now());
                c.setResolutionSummary(req.comment());
            } else if ("CLOSED".equals(newStatus)) {
                c.setClosedAt(Instant.now());
            }
        }
        if ("ROLE_ADMIN".equals(actor.getRoleName()) && req.priority() != null && VALID_PRIORITIES.contains(req.priority().toUpperCase())) {
            c.setPriority(req.priority().toUpperCase());
        }
        complaintRepo.save(c);

        addHistory(c.getId(), user, oldStatus, c.getStatus(),
                internal ? "INTERNAL_NOTE" : "STATUS_CHANGE",
                req.comment() != null && !req.comment().isBlank() ? req.comment() : "Status updated to " + newStatus,
                internal);

        if (!internal && !isStudent) {
            notificationService.notifyUser(c.getStudent().getId(),
                    c.getComplaintCode() + " → " + newStatus.replace('_', ' '),
                    req.comment() != null && !req.comment().isBlank() ? req.comment() : "Your complaint status was updated.",
                    "COMPLAINT", "COMPLAINT", c.getId());
        } else if (isStudent) {
            assignRepo.findFirstByComplaintIdAndIsActiveTrueOrderByAssignedAtDesc(c.getId()).ifPresent(a -> {
                if (a.getTeacher() != null) {
                    notificationService.notifyUser(a.getTeacher().getId(),
                            "Student replied on " + c.getComplaintCode(),
                            req.comment() != null ? req.comment() : "Status updated to " + newStatus,
                            "COMPLAINT", "COMPLAINT", c.getId());
                }
            });
        }

        auditService.log(user, internal ? "INTERNAL_NOTE" : "STATUS_UPDATE", "COMPLAINT", c.getId(),
                oldStatus + " -> " + c.getStatus());
        return toDto(c, actor, true);
    }

    @Transactional
    public ComplaintDto reopen(Long id, ReopenRequest req, UserPrincipal actor) {
        Complaint c = findAccessible(id, actor);
        User user = userRepo.findById(actor.getId()).orElseThrow();
        if (!Set.of("RESOLVED", "CLOSED").contains(c.getStatus())) {
            throw new BadRequestException("Only RESOLVED or CLOSED complaints can be reopened.");
        }
        String oldStatus = c.getStatus();
        c.setStatus("REOPENED");
        c.setReopenReason(req.reason().trim());
        c.setReopenCount((c.getReopenCount() == null ? 0 : c.getReopenCount()) + 1);
        c.setDueAt(Instant.now().plus(Duration.ofHours(48)));
        complaintRepo.save(c);

        addHistory(c.getId(), user, oldStatus, "REOPENED", "REOPENED", req.reason().trim(), false);
        assignRepo.findFirstByComplaintIdAndIsActiveTrueOrderByAssignedAtDesc(c.getId()).ifPresent(a -> {
            if (a.getTeacher() != null) {
                notificationService.notifyUser(a.getTeacher().getId(),
                        "Complaint Reopened: " + c.getComplaintCode(),
                        req.reason().trim(), "ESCALATION", "COMPLAINT", c.getId());
            }
        });
        auditService.log(user, "REOPEN_COMPLAINT", "COMPLAINT", c.getId(), req.reason().trim());
        return toDto(c, actor, true);
    }

    @Transactional
    public ComplaintDto submitFeedback(Long id, FeedbackRequest req, UserPrincipal actor) {
        Complaint c = findAccessible(id, actor);
        if (!c.getStudent().getId().equals(actor.getId())) {
            throw new ForbiddenException("Only the reporting student can rate this resolution.");
        }
        if (!Set.of("RESOLVED", "CLOSED").contains(c.getStatus())) {
            throw new BadRequestException("Feedback can only be submitted after a complaint is resolved.");
        }
        Feedback fb = feedbackRepo.findByComplaintId(c.getId()).orElseGet(Feedback::new);
        fb.setComplaintId(c.getId());
        fb.setStudentId(actor.getId());
        fb.setRating(req.rating());
        fb.setComment(req.comment());
        feedbackRepo.save(fb);

        if ("RESOLVED".equals(c.getStatus())) {
            c.setStatus("CLOSED");
            c.setClosedAt(Instant.now());
            complaintRepo.save(c);
            User student = userRepo.findById(actor.getId()).orElseThrow();
            addHistory(c.getId(), student, "RESOLVED", "CLOSED", "FEEDBACK_CLOSED",
                    "Student rated resolution " + req.rating() + "/5 and closed ticket.", false);
        }
        return toDto(c, actor, true);
    }

    @Transactional
    public ComplaintDto escalate(Long id, String reason, UserPrincipal actor) {
        if (!"ROLE_ADMIN".equals(actor.getRoleName())) {
            throw new ForbiddenException("Only administrators can manually escalate complaints.");
        }
        Complaint c = complaintRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Complaint not found."));
        User admin = userRepo.findById(actor.getId()).orElseThrow();
        c.setIsEscalated(true);
        c.setEscalationReason(reason != null && !reason.isBlank() ? reason : "Manually escalated by administrator.");
        c.setEscalatedAt(Instant.now());
        if (!"URGENT".equals(c.getPriority())) c.setPriority("URGENT");
        complaintRepo.save(c);
        addHistory(c.getId(), admin, c.getStatus(), c.getStatus(), "ESCALATION", c.getEscalationReason(), true);
        auditService.log(admin, "ESCALATE_COMPLAINT", "COMPLAINT", c.getId(), c.getEscalationReason());
        return toDto(c, actor, true);
    }

    @Transactional
    public AttachmentDto uploadAttachment(Long complaintId, MultipartFile file, UserPrincipal actor) {
        Complaint c = findAccessible(complaintId, actor);
        long maxMb = Long.parseLong(settingRepo.findBySettingKey("max_upload_size_mb")
                .map(SystemSetting::getSettingValue).orElse("5"));
        var saved = FileValidationUtil.validateAndSave(file, uploadDir, maxMb * 1024L * 1024L);

        ComplaintAttachment att = new ComplaintAttachment();
        att.setComplaintId(c.getId());
        att.setUploadedBy(actor.getId());
        att.setOriginalFilename(saved.originalName());
        att.setStoredFilename(saved.storedName());
        att.setStoragePath(saved.storagePath());
        att.setContentType(saved.contentType());
        att.setFileSizeBytes(saved.size());
        att = attachRepo.save(att);

        User u = userRepo.findById(actor.getId()).orElse(null);
        auditService.log(u, "UPLOAD_ATTACHMENT", "COMPLAINT", c.getId(), "Uploaded " + saved.originalName());
        return new AttachmentDto(att.getId(), att.getOriginalFilename(), att.getContentType(), att.getFileSizeBytes(), att.getCreatedAt());
    }

    public record DownloadFile(byte[] bytes, String filename, String contentType) {}

    public DownloadFile downloadAttachment(Long attachmentId, UserPrincipal actor) {
        ComplaintAttachment att = attachRepo.findById(attachmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Attachment not found."));
        // Enforce RBAC against the parent complaint
        findAccessible(att.getComplaintId(), actor);
        try {
            Path p = Paths.get(att.getStoragePath());
            return new DownloadFile(Files.readAllBytes(p), att.getOriginalFilename(), att.getContentType());
        } catch (Exception ex) {
            throw new ResourceNotFoundException("Stored attachment file could not be read.");
        }
    }

    /**
     * Scheduled automatic escalation runs every 15 minutes when enabled in system_settings.
     */
    @Scheduled(fixedDelay = 900_000L, initialDelay = 120_000L)
    @Transactional
    public void autoEscalateOverdue() {
        boolean enabled = Boolean.parseBoolean(settingRepo.findBySettingKey("auto_escalation_enabled")
                .map(SystemSetting::getSettingValue).orElse("true"));
        if (!enabled) return;

        List<Complaint> overdue = complaintRepo.findByStatusNotInAndDueAtBeforeAndIsEscalatedFalse(
                List.of("RESOLVED", "CLOSED", "REJECTED"), Instant.now());

        for (Complaint c : overdue) {
            c.setIsEscalated(true);
            c.setEscalatedAt(Instant.now());
            c.setEscalationReason("Automatically escalated after exceeding SLA deadline.");
            complaintRepo.save(c);
            addHistory(c.getId(), null, c.getStatus(), c.getStatus(), "ESCALATION", c.getEscalationReason(), true);
            auditService.log(null, "AUTO_ESCALATION", "COMPLAINT", c.getId(), c.getComplaintCode() + " exceeded SLA.");
        }
    }

    private Complaint findAccessible(Long id, UserPrincipal actor) {
        Complaint c = complaintRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found."));
        String role = actor.getRoleName();
        if ("ROLE_ADMIN".equals(role)) return c;
        if ("ROLE_STUDENT".equals(role) && c.getStudent().getId().equals(actor.getId())) return c;
        if ("ROLE_TEACHER".equals(role)) {
            boolean assigned = assignRepo.existsByComplaintIdAndTeacherIdAndIsActiveTrue(c.getId(), actor.getId());
            boolean sameDept = actor.getDepartmentId() != null && c.getDepartment() != null
                    && actor.getDepartmentId().equals(c.getDepartment().getId());
            if (assigned || sameDept) return c;
        }
        throw new ForbiddenException("You are not authorized to access this complaint.");
    }

    private String generateCode() {
        int year = Year.now().getValue();
        long next = complaintRepo.count() + 1;
        return String.format("CC-%d-%04d", year, next);
    }

    private int getSlaHours(String priority, int fallback) {
        String key = "sla_hours_" + priority.toLowerCase(Locale.ROOT);
        return settingRepo.findBySettingKey(key)
                .map(s -> {
                    try { return Integer.parseInt(s.getSettingValue()); } catch (Exception e) { return fallback; }
                }).orElse(fallback);
    }

    private void addHistory(Long complaintId, User actor, String oldStatus, String newStatus,
                            String actionType, String comment, boolean isInternal) {
        ComplaintHistory h = new ComplaintHistory();
        h.setComplaintId(complaintId);
        h.setChangedBy(actor);
        h.setOldStatus(oldStatus);
        h.setNewStatus(newStatus);
        h.setActionType(actionType);
        h.setComment(comment);
        h.setIsInternal(isInternal);
        historyRepo.save(h);
    }

    public ComplaintDto toDto(Complaint c, UserPrincipal viewer, boolean includeDetails) {
        boolean isAdmin = viewer != null && "ROLE_ADMIN".equals(viewer.getRoleName());
        boolean isOwner = viewer != null && c.getStudent().getId().equals(viewer.getId());
        boolean maskStudent = Boolean.TRUE.equals(c.getIsAnonymous()) && !isAdmin && !isOwner;

        String regNo = null;
        if (!maskStudent) {
            regNo = studentProfileRepo.findByUserId(c.getStudent().getId())
                    .map(StudentProfile::getRegisterNumber).orElse(null);
        }

        ComplaintAssignment activeAssign = assignRepo.findFirstByComplaintIdAndIsActiveTrueOrderByAssignedAtDesc(c.getId()).orElse(null);

        List<AttachmentDto> attachments = includeDetails
                ? attachRepo.findByComplaintIdOrderByCreatedAtAsc(c.getId()).stream()
                    .map(a -> new AttachmentDto(a.getId(), a.getOriginalFilename(), a.getContentType(), a.getFileSizeBytes(), a.getCreatedAt()))
                    .toList()
                : List.of();

        List<HistoryDto> history = includeDetails
                ? (viewer != null && "ROLE_STUDENT".equals(viewer.getRoleName())
                    ? historyRepo.findByComplaintIdAndIsInternalFalseOrderByCreatedAtAsc(c.getId())
                    : historyRepo.findByComplaintIdOrderByCreatedAtAsc(c.getId()))
                    .stream()
                    .map(h -> {
                        boolean hideActor = Boolean.TRUE.equals(c.getIsAnonymous()) && h.getChangedBy() != null
                                && h.getChangedBy().getId().equals(c.getStudent().getId()) && !isAdmin && !isOwner;
                        return new HistoryDto(
                                h.getId(), h.getOldStatus(), h.getNewStatus(), h.getActionType(), h.getComment(), h.getIsInternal(),
                                hideActor ? "Anonymous Student" : (h.getChangedBy() != null ? h.getChangedBy().getFullName() : "CampusCare System"),
                                h.getChangedBy() != null ? h.getChangedBy().getRole().getName() : "SYSTEM",
                                h.getCreatedAt()
                        );
                    }).toList()
                : List.of();

        FeedbackDto fb = feedbackRepo.findByComplaintId(c.getId())
                .map(f -> new FeedbackDto(f.getRating(), f.getComment(), f.getCreatedAt()))
                .orElse(null);

        return new ComplaintDto(
                c.getId(), c.getComplaintCode(), c.getTitle(), c.getDescription(),
                c.getCategory().getId(), c.getCategory().getName(),
                c.getDepartment() != null ? c.getDepartment().getId() : null,
                c.getDepartment() != null ? c.getDepartment().getName() : null,
                c.getPriority(), c.getSuggestedCategory(), c.getSuggestedPriority(),
                c.getStatus(), c.getIsAnonymous(), c.getIsEscalated(), c.getEscalationReason(),
                maskStudent ? "Anonymous Student" : c.getStudent().getFullName(),
                maskStudent ? null : c.getStudent().getEmail(),
                maskStudent ? null : regNo,
                activeAssign != null && activeAssign.getTeacher() != null ? activeAssign.getTeacher().getId() : null,
                activeAssign != null && activeAssign.getTeacher() != null ? activeAssign.getTeacher().getFullName() : null,
                c.getDueAt(), c.getResolvedAt(), c.getClosedAt(),
                c.getResolutionSummary(), c.getReopenReason(), c.getReopenCount(),
                c.getCreatedAt(), c.getUpdatedAt(), attachments, history, fb
        );
    }
}
