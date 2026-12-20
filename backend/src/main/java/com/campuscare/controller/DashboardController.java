package com.campuscare.controller;

import com.campuscare.dto.ComplaintDtos.ComplaintDto;
import com.campuscare.security.UserPrincipal;
import com.campuscare.service.AdminService;
import com.campuscare.service.AuthService;
import com.campuscare.service.CampusService;
import com.campuscare.service.ComplaintService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final AuthService authService;
    private final ComplaintService complaintService;
    private final CampusService campusService;
    private final AdminService adminService;

    public DashboardController(AuthService authService, ComplaintService complaintService,
                               CampusService campusService, AdminService adminService) {
        this.authService = authService;
        this.complaintService = complaintService;
        this.campusService = campusService;
        this.adminService = adminService;
    }

    @GetMapping("/student")
    public Map<String, Object> studentDashboard(@AuthenticationPrincipal UserPrincipal actor) {
        List<ComplaintDto> complaints = complaintService.listForUser(actor, null, null, null, null);
        Map<String, Long> complaintStats = new LinkedHashMap<>();
        complaintStats.put("total", (long) complaints.size());
        complaintStats.put("pending", complaints.stream().filter(c -> Set.of("SUBMITTED", "ASSIGNED", "UNDER_REVIEW", "REOPENED").contains(c.status())).count());
        complaintStats.put("inProgress", complaints.stream().filter(c -> Set.of("IN_PROGRESS", "AWAITING_STUDENT_RESPONSE").contains(c.status())).count());
        complaintStats.put("resolved", complaints.stream().filter(c -> Set.of("RESOLVED", "CLOSED").contains(c.status())).count());

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("profile", authService.getMe(actor.getId()));
        out.put("academics", campusService.getAcademics(actor));
        out.put("complaintStats", complaintStats);
        out.put("recentComplaints", complaints.stream().limit(5).toList());
        out.put("tasks", campusService.getTasks(actor.getId()).stream().limit(6).toList());
        out.put("announcements", campusService.getAnnouncements(null, null).stream().limit(5).toList());
        out.put("events", campusService.getEvents(null).stream().limit(6).toList());
        out.put("resources", campusService.getResources(null).stream().limit(5).toList());
        out.put("directory", campusService.getDirectory(null, null).stream().limit(6).toList());
        out.put("messages", campusService.getMessages(actor.getId()).stream().limit(5).toList());
        out.put("notifications", campusService.getNotifications(actor.getId()).stream().limit(5).toList());
        out.put("balances", campusService.getBalances(actor));
        out.put("unread", campusService.getUnreadCounts(actor.getId()));
        out.put("preferences", campusService.getPreferences(actor.getId()));
        return out;
    }

    @GetMapping("/teacher")
    public Map<String, Object> teacherDashboard(@AuthenticationPrincipal UserPrincipal actor) {
        List<ComplaintDto> assigned = complaintService.listForUser(actor, "assigned", null, null, null);
        long pending = assigned.stream().filter(c -> Set.of("SUBMITTED", "ASSIGNED", "UNDER_REVIEW", "REOPENED").contains(c.status())).count();
        long inProg = assigned.stream().filter(c -> Set.of("IN_PROGRESS", "AWAITING_STUDENT_RESPONSE").contains(c.status())).count();
        long resolved = assigned.stream().filter(c -> Set.of("RESOLVED", "CLOSED").contains(c.status())).count();
        long overdue = assigned.stream().filter(c -> c.dueAt() != null && c.dueAt().isBefore(Instant.now())
                && !Set.of("RESOLVED", "CLOSED", "REJECTED").contains(c.status())).count();

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("profile", authService.getMe(actor.getId()));
        out.put("stats", Map.of(
                "totalAssigned", (long) assigned.size(),
                "pending", pending,
                "inProgress", inProg,
                "resolved", resolved,
                "overdue", overdue
        ));
        out.put("assignedComplaints", assigned.stream().limit(8).toList());
        out.put("events", campusService.getEvents(null).stream().limit(5).toList());
        out.put("announcements", campusService.getAnnouncements(null, null).stream().limit(5).toList());
        out.put("tasks", campusService.getTasks(actor.getId()).stream().limit(5).toList());
        out.put("activity", campusService.getActivityFeed(actor).stream().limit(6).toList());
        out.put("unread", campusService.getUnreadCounts(actor.getId()));
        return out;
    }

    @GetMapping("/admin")
    public Map<String, Object> adminDashboard(@AuthenticationPrincipal UserPrincipal actor) {
        Map<String, Object> out = new LinkedHashMap<>(adminService.getAnalytics());
        out.put("profile", authService.getMe(actor.getId()));
        out.put("recentComplaints", complaintService.listForUser(actor, null, null, null, null).stream().limit(8).toList());
        out.put("unread", campusService.getUnreadCounts(actor.getId()));
        return out;
    }
}
