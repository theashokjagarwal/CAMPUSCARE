package com.campuscare.service;

import com.campuscare.dto.CampusDtos.*;
import com.campuscare.entity.*;
import com.campuscare.exception.ForbiddenException;
import com.campuscare.exception.ResourceNotFoundException;
import com.campuscare.repository.*;
import com.campuscare.security.UserPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

@Service
public class CampusService {

    private final StudentProfileRepository studentRepo;
    private final FacultyProfileRepository facultyRepo;
    private final EnrollmentRepository enrollmentRepo;
    private final AcademicAssignmentRepository academicAssignRepo;
    private final TaskItemRepository taskRepo;
    private final AnnouncementRepository announcementRepo;
    private final CampusEventRepository eventRepo;
    private final ResourceItemRepository resourceRepo;
    private final ServiceBalanceRepository balanceRepo;
    private final MessageRepository messageRepo;
    private final NotificationRepository notificationRepo;
    private final DashboardPreferenceRepository prefRepo;
    private final UserRepository userRepo;
    private final DepartmentRepository deptRepo;
    private final SubjectRepository subjectRepo;
    private final ComplaintService complaintService;
    private final NotificationService notificationService;

    public CampusService(
            StudentProfileRepository studentRepo,
            FacultyProfileRepository facultyRepo,
            EnrollmentRepository enrollmentRepo,
            AcademicAssignmentRepository academicAssignRepo,
            TaskItemRepository taskRepo,
            AnnouncementRepository announcementRepo,
            CampusEventRepository eventRepo,
            ResourceItemRepository resourceRepo,
            ServiceBalanceRepository balanceRepo,
            MessageRepository messageRepo,
            NotificationRepository notificationRepo,
            DashboardPreferenceRepository prefRepo,
            UserRepository userRepo,
            DepartmentRepository deptRepo,
            SubjectRepository subjectRepo,
            ComplaintService complaintService,
            NotificationService notificationService) {
        this.studentRepo = studentRepo;
        this.facultyRepo = facultyRepo;
        this.enrollmentRepo = enrollmentRepo;
        this.academicAssignRepo = academicAssignRepo;
        this.taskRepo = taskRepo;
        this.announcementRepo = announcementRepo;
        this.eventRepo = eventRepo;
        this.resourceRepo = resourceRepo;
        this.balanceRepo = balanceRepo;
        this.messageRepo = messageRepo;
        this.notificationRepo = notificationRepo;
        this.prefRepo = prefRepo;
        this.userRepo = userRepo;
        this.deptRepo = deptRepo;
        this.subjectRepo = subjectRepo;
        this.complaintService = complaintService;
        this.notificationService = notificationService;
    }

    public Map<String, Object> getAcademics(UserPrincipal actor) {
        Map<String, Object> out = new LinkedHashMap<>();
        StudentProfile sp = studentRepo.findByUserId(actor.getId()).orElse(null);
        if (sp == null) {
            out.put("subjects", List.of());
            out.put("assignments", academicAssignRepo.findAllByOrderByDueDateAsc());
            return out;
        }
        List<Enrollment> enrollments = enrollmentRepo.findByStudentProfileId(sp.getId());
        List<Long> subjectIds = enrollments.stream().map(e -> e.getSubject().getId()).toList();
        out.put("profile", sp);
        out.put("enrollments", enrollments);
        out.put("assignments", subjectIds.isEmpty() ? List.of() : academicAssignRepo.findBySubjectIdInOrderByDueDateAsc(subjectIds));
        return out;
    }

    public List<TaskItem> getTasks(Long userId) {
        return taskRepo.findByUserIdOrderByIsCompletedAscDueDateAsc(userId);
    }

    @Transactional
    public TaskItem createTask(Long userId, TaskRequest req) {
        TaskItem t = new TaskItem();
        t.setUserId(userId);
        t.setTitle(req.title().trim());
        t.setDescription(req.description());
        t.setTaskType(req.taskType() != null ? req.taskType().toUpperCase() : "PERSONAL");
        t.setPriority(req.priority() != null ? req.priority().toUpperCase() : "MEDIUM");
        t.setDueDate(parseInstant(req.dueDate()));
        t.setIsCompleted(Boolean.TRUE.equals(req.isCompleted()));
        return taskRepo.save(t);
    }

    @Transactional
    public TaskItem updateTask(Long userId, Long taskId, TaskRequest req) {
        TaskItem t = taskRepo.findById(taskId).orElseThrow(() -> new ResourceNotFoundException("Task not found."));
        if (!t.getUserId().equals(userId)) throw new ForbiddenException("Cannot edit another user's task.");
        t.setTitle(req.title().trim());
        t.setDescription(req.description());
        if (req.taskType() != null) t.setTaskType(req.taskType().toUpperCase());
        if (req.priority() != null) t.setPriority(req.priority().toUpperCase());
        if (req.dueDate() != null) t.setDueDate(parseInstant(req.dueDate()));
        if (req.isCompleted() != null) {
            t.setIsCompleted(req.isCompleted());
            t.setCompletedAt(req.isCompleted() ? Instant.now() : null);
        }
        return taskRepo.save(t);
    }

    @Transactional
    public void deleteTask(Long userId, Long taskId) {
        TaskItem t = taskRepo.findById(taskId).orElseThrow(() -> new ResourceNotFoundException("Task not found."));
        if (!t.getUserId().equals(userId)) throw new ForbiddenException("Cannot delete another user's task.");
        taskRepo.delete(t);
    }

    public List<Announcement> getAnnouncements(String category, String q) {
        return announcementRepo.findAllByOrderByIsPinnedDescPublishedAtDesc().stream()
                .filter(a -> category == null || category.isBlank() || a.getCategory().equalsIgnoreCase(category))
                .filter(a -> q == null || q.isBlank() || (a.getTitle() + " " + a.getBody()).toLowerCase().contains(q.toLowerCase()))
                .toList();
    }

    @Transactional
    public Announcement createAnnouncement(UserPrincipal actor, AnnouncementRequest req) {
        if ("ROLE_STUDENT".equals(actor.getRoleName())) throw new ForbiddenException("Students cannot publish announcements.");
        Announcement a = new Announcement();
        a.setTitle(req.title().trim());
        a.setBody(req.body().trim());
        a.setCategory(req.category() != null ? req.category().toUpperCase() : "COLLEGE");
        a.setIsPinned(Boolean.TRUE.equals(req.isPinned()));
        a.setCreatedBy(actor.getId());
        a.setPublishedAt(Instant.now());
        if (req.departmentId() != null) a.setDepartment(deptRepo.findById(req.departmentId()).orElse(null));
        return announcementRepo.save(a);
    }

    public List<CampusEvent> getEvents(String type) {
        return eventRepo.findAllByOrderByStartAtAsc().stream()
                .filter(e -> type == null || type.isBlank() || e.getEventType().equalsIgnoreCase(type))
                .toList();
    }

    @Transactional
    public CampusEvent createEvent(UserPrincipal actor, EventRequest req) {
        if (!"ROLE_ADMIN".equals(actor.getRoleName()) && !"ROLE_TEACHER".equals(actor.getRoleName())) {
            throw new ForbiddenException("Only faculty or admins can create events.");
        }
        CampusEvent ev = new CampusEvent();
        ev.setTitle(req.title().trim());
        ev.setDescription(req.description());
        ev.setEventType(req.eventType() != null ? req.eventType().toUpperCase() : "EVENT");
        ev.setLocation(req.location());
        ev.setStartAt(parseInstant(req.startAt()) != null ? parseInstant(req.startAt()) : Instant.now());
        ev.setEndAt(parseInstant(req.endAt()));
        ev.setCreatedBy(actor.getId());
        if (req.departmentId() != null) ev.setDepartment(deptRepo.findById(req.departmentId()).orElse(null));
        return eventRepo.save(ev);
    }

    public List<ResourceItem> getResources(String type) {
        return resourceRepo.findAllByOrderByCreatedAtDesc().stream()
                .filter(r -> type == null || type.isBlank() || r.getResourceType().equalsIgnoreCase(type))
                .toList();
    }

    @Transactional
    public ResourceItem createResource(UserPrincipal actor, ResourceRequest req) {
        if ("ROLE_STUDENT".equals(actor.getRoleName())) throw new ForbiddenException("Only staff can publish resources.");
        ResourceItem r = new ResourceItem();
        r.setTitle(req.title().trim());
        r.setDescription(req.description());
        r.setResourceType(req.resourceType() != null ? req.resourceType().toUpperCase() : "STUDY_MATERIAL");
        r.setExternalUrl(req.externalUrl());
        r.setUploadedBy(actor.getId());
        if (req.subjectId() != null) r.setSubject(subjectRepo.findById(req.subjectId()).orElse(null));
        if (req.departmentId() != null) r.setDepartment(deptRepo.findById(req.departmentId()).orElse(null));
        return resourceRepo.save(r);
    }

    public List<DirectoryItemDto> getDirectory(String q, String role) {
        return userRepo.findByIsActiveTrueOrderByFullNameAsc().stream()
                .filter(u -> role == null || role.isBlank() || u.getRole().getName().equalsIgnoreCase(role))
                .filter(u -> !"ROLE_STUDENT".equals(u.getRole().getName()) || "ROLE_STUDENT".equalsIgnoreCase(role))
                .filter(u -> {
                    if (q == null || q.isBlank()) return true;
                    String s = q.toLowerCase();
                    String dept = u.getDepartment() != null ? u.getDepartment().getName().toLowerCase() : "";
                    return u.getFullName().toLowerCase().contains(s) || dept.contains(s) || u.getEmail().toLowerCase().contains(s);
                })
                .map(u -> {
                    FacultyProfile fp = facultyRepo.findByUserId(u.getId()).orElse(null);
                    return new DirectoryItemDto(
                            u.getId(), u.getFullName(), u.getEmail(), u.getRole().getName(),
                            u.getDepartment() != null ? u.getDepartment().getName() : "Campus-wide",
                            u.getPhone(),
                            fp != null ? fp.getDesignation() : ("ROLE_ADMIN".equals(u.getRole().getName()) ? "System Administrator" : "Student"),
                            fp != null ? fp.getOfficeRoom() : null,
                            fp != null ? fp.getCabinHours() : null
                    );
                }).toList();
    }

    public List<MessageDto> getMessages(Long userId) {
        return messageRepo.findByRecipientIdOrSenderIdOrderByCreatedAtDesc(userId, userId).stream()
                .map(m -> new MessageDto(
                        m.getId(), m.getSender().getId(), m.getSender().getFullName(), m.getSender().getRole().getName(),
                        m.getRecipient().getId(), m.getRecipient().getFullName(), m.getComplaintId(),
                        m.getSubject(), m.getBody(), m.getIsRead(), m.getCreatedAt()
                )).toList();
    }

    @Transactional
    public MessageDto sendMessage(Long senderId, MessageRequest req) {
        User sender = userRepo.findById(senderId).orElseThrow();
        User recipient = userRepo.findById(req.recipientId())
                .orElseThrow(() -> new ResourceNotFoundException("Recipient not found."));
        Message m = new Message();
        m.setSender(sender);
        m.setRecipient(recipient);
        m.setComplaintId(req.complaintId());
        m.setSubject(req.subject());
        m.setBody(req.body().trim());
        m.setIsRead(false);
        m = messageRepo.save(m);
        notificationService.notifyUser(recipient.getId(), "New Message from " + sender.getFullName(),
                req.subject() != null ? req.subject() : req.body(), "MESSAGE", "MESSAGE", m.getId());
        return new MessageDto(m.getId(), sender.getId(), sender.getFullName(), sender.getRole().getName(),
                recipient.getId(), recipient.getFullName(), m.getComplaintId(), m.getSubject(), m.getBody(), m.getIsRead(), m.getCreatedAt());
    }

    @Transactional
    public void markMessageRead(Long userId, Long id) {
        Message m = messageRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Message not found."));
        if (!m.getRecipient().getId().equals(userId)) return;
        m.setIsRead(true);
        m.setReadAt(Instant.now());
        messageRepo.save(m);
    }

    public List<Notification> getNotifications(Long userId) {
        return notificationRepo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public void markNotificationRead(Long userId, Long id) {
        Notification n = notificationRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Notification not found."));
        if (!n.getUserId().equals(userId)) return;
        n.setIsRead(true);
        n.setReadAt(Instant.now());
        notificationRepo.save(n);
    }

    @Transactional
    public void markAllNotificationsRead(Long userId) {
        notificationRepo.findByUserIdOrderByCreatedAtDesc(userId).forEach(n -> {
            if (!Boolean.TRUE.equals(n.getIsRead())) {
                n.setIsRead(true);
                n.setReadAt(Instant.now());
                notificationRepo.save(n);
            }
        });
    }

    public Map<String, Long> getUnreadCounts(Long userId) {
        return Map.of(
                "notifications", notificationRepo.countByUserIdAndIsReadFalse(userId),
                "messages", messageRepo.countByRecipientIdAndIsReadFalse(userId)
        );
    }

    public List<ServiceBalance> getBalances(UserPrincipal actor) {
        if ("ROLE_ADMIN".equals(actor.getRoleName())) return balanceRepo.findAll();
        return balanceRepo.findByStudentUserIdOrderByCreatedAtDesc(actor.getId());
    }

    @Transactional
    public ServiceBalance createBalance(UserPrincipal actor, BalanceRequest req) {
        if (!"ROLE_ADMIN".equals(actor.getRoleName())) throw new ForbiddenException("Admin only.");
        ServiceBalance b = new ServiceBalance();
        b.setStudentUserId(req.studentUserId());
        b.setTitle(req.title().trim());
        b.setDescription(req.description());
        b.setAmount(req.amount());
        b.setDueDate(req.dueDate());
        b.setStatus(req.status() != null ? req.status().toUpperCase() : "PENDING");
        b.setReferenceNo("CC-FEE-" + System.currentTimeMillis() % 1000000);
        return balanceRepo.save(b);
    }

    public DashboardPreference getPreferences(Long userId) {
        return prefRepo.findByUserId(userId).orElseGet(() -> {
            DashboardPreference p = new DashboardPreference();
            p.setUserId(userId);
            p.setWidgetOrder("[\"overview\",\"complaints\",\"academics\",\"tasks\",\"announcements\",\"events\",\"resources\",\"messages\",\"directory\",\"support\",\"profile\",\"balances\"]");
            p.setHiddenWidgets("[]");
            p.setShortcutsJson("[]");
            return p;
        });
    }

    @Transactional
    public DashboardPreference savePreferences(Long userId, PreferenceRequest req) {
        DashboardPreference p = prefRepo.findByUserId(userId).orElseGet(() -> {
            DashboardPreference np = new DashboardPreference();
            np.setUserId(userId);
            return np;
        });
        if (req.widgetOrder() != null) p.setWidgetOrder(req.widgetOrder());
        if (req.hiddenWidgets() != null) p.setHiddenWidgets(req.hiddenWidgets());
        if (req.shortcutsJson() != null) p.setShortcutsJson(req.shortcutsJson());
        return prefRepo.save(p);
    }

    public Map<String, Object> globalSearch(UserPrincipal actor, String query) {
        String q = query == null ? "" : query.trim();
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("complaints", complaintService.listForUser(actor, null, null, null, q).stream().limit(5).toList());
        res.put("announcements", getAnnouncements(null, q).stream().limit(5).toList());
        res.put("directory", getDirectory(q, null).stream().limit(5).toList());
        res.put("resources", getResources(null).stream()
                .filter(r -> q.isBlank() || r.getTitle().toLowerCase().contains(q.toLowerCase()))
                .limit(5).toList());
        return res;
    }

    public List<Map<String, Object>> getActivityFeed(UserPrincipal actor) {
        List<Map<String, Object>> feed = new ArrayList<>();
        notificationRepo.findByUserIdOrderByCreatedAtDesc(actor.getId()).stream().limit(15).forEach(n -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("type", n.getType());
            item.put("title", n.getTitle());
            item.put("detail", n.getMessage());
            item.put("time", n.getCreatedAt());
            feed.add(item);
        });
        announcementRepo.findAllByOrderByIsPinnedDescPublishedAtDesc().stream().limit(5).forEach(a -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("type", "ANNOUNCEMENT");
            item.put("title", a.getTitle());
            item.put("detail", a.getCategory() + " notice");
            item.put("time", a.getPublishedAt());
            feed.add(item);
        });
        return feed;
    }

    private Instant parseInstant(String val) {
        if (val == null || val.isBlank()) return null;
        try {
            return Instant.parse(val);
        } catch (Exception e1) {
            try {
                return LocalDate.parse(val.substring(0, 10)).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant();
            } catch (Exception e2) {
                return null;
            }
        }
    }
}
