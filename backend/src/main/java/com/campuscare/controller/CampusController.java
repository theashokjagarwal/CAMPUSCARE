package com.campuscare.controller;

import com.campuscare.dto.CampusDtos.*;
import com.campuscare.entity.*;
import com.campuscare.security.UserPrincipal;
import com.campuscare.service.CampusService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/campus")
public class CampusController {

    private final CampusService campusService;

    public CampusController(CampusService campusService) {
        this.campusService = campusService;
    }

    @GetMapping("/academics")
    public Map<String, Object> academics(@AuthenticationPrincipal UserPrincipal actor) {
        return campusService.getAcademics(actor);
    }

    @GetMapping("/tasks")
    public List<TaskItem> listTasks(@AuthenticationPrincipal UserPrincipal actor) {
        return campusService.getTasks(actor.getId());
    }

    @PostMapping("/tasks")
    public TaskItem createTask(@AuthenticationPrincipal UserPrincipal actor, @Valid @RequestBody TaskRequest req) {
        return campusService.createTask(actor.getId(), req);
    }

    @PutMapping("/tasks/{id}")
    public TaskItem updateTask(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal actor, @Valid @RequestBody TaskRequest req) {
        return campusService.updateTask(actor.getId(), id, req);
    }

    @DeleteMapping("/tasks/{id}")
    public Map<String, String> deleteTask(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal actor) {
        campusService.deleteTask(actor.getId(), id);
        return Map.of("message", "Task deleted.");
    }

    @GetMapping("/announcements")
    public List<Announcement> listAnnouncements(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String q) {
        return campusService.getAnnouncements(category, q);
    }

    @PostMapping("/announcements")
    public Announcement createAnnouncement(@AuthenticationPrincipal UserPrincipal actor, @Valid @RequestBody AnnouncementRequest req) {
        return campusService.createAnnouncement(actor, req);
    }

    @GetMapping("/events")
    public List<CampusEvent> listEvents(@RequestParam(required = false) String type) {
        return campusService.getEvents(type);
    }

    @PostMapping("/events")
    public CampusEvent createEvent(@AuthenticationPrincipal UserPrincipal actor, @Valid @RequestBody EventRequest req) {
        return campusService.createEvent(actor, req);
    }

    @GetMapping("/resources")
    public List<ResourceItem> listResources(@RequestParam(required = false) String type) {
        return campusService.getResources(type);
    }

    @PostMapping("/resources")
    public ResourceItem createResource(@AuthenticationPrincipal UserPrincipal actor, @Valid @RequestBody ResourceRequest req) {
        return campusService.createResource(actor, req);
    }

    @GetMapping("/directory")
    public List<DirectoryItemDto> directory(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String role) {
        return campusService.getDirectory(q, role);
    }

    @GetMapping("/messages")
    public List<MessageDto> messages(@AuthenticationPrincipal UserPrincipal actor) {
        return campusService.getMessages(actor.getId());
    }

    @PostMapping("/messages")
    public MessageDto sendMessage(@AuthenticationPrincipal UserPrincipal actor, @Valid @RequestBody MessageRequest req) {
        return campusService.sendMessage(actor.getId(), req);
    }

    @PatchMapping("/messages/{id}/read")
    public void markMessageRead(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal actor) {
        campusService.markMessageRead(actor.getId(), id);
    }

    @GetMapping("/notifications")
    public List<Notification> notifications(@AuthenticationPrincipal UserPrincipal actor) {
        return campusService.getNotifications(actor.getId());
    }

    @PatchMapping("/notifications/{id}/read")
    public void markNotifRead(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal actor) {
        campusService.markNotificationRead(actor.getId(), id);
    }

    @PostMapping("/notifications/read-all")
    public void markAllNotifsRead(@AuthenticationPrincipal UserPrincipal actor) {
        campusService.markAllNotificationsRead(actor.getId());
    }

    @GetMapping("/unread-counts")
    public Map<String, Long> unreadCounts(@AuthenticationPrincipal UserPrincipal actor) {
        return campusService.getUnreadCounts(actor.getId());
    }

    @GetMapping("/balances")
    public List<ServiceBalance> balances(@AuthenticationPrincipal UserPrincipal actor) {
        return campusService.getBalances(actor);
    }

    @PostMapping("/balances")
    public ServiceBalance createBalance(@AuthenticationPrincipal UserPrincipal actor, @Valid @RequestBody BalanceRequest req) {
        return campusService.createBalance(actor, req);
    }

    @GetMapping("/preferences")
    public DashboardPreference getPreferences(@AuthenticationPrincipal UserPrincipal actor) {
        return campusService.getPreferences(actor.getId());
    }

    @PutMapping("/preferences")
    public DashboardPreference savePreferences(@AuthenticationPrincipal UserPrincipal actor, @RequestBody PreferenceRequest req) {
        return campusService.savePreferences(actor.getId(), req);
    }

    @GetMapping("/search")
    public Map<String, Object> search(@AuthenticationPrincipal UserPrincipal actor, @RequestParam(defaultValue = "") String q) {
        return campusService.globalSearch(actor, q);
    }

    @GetMapping("/activity")
    public List<Map<String, Object>> activity(@AuthenticationPrincipal UserPrincipal actor) {
        return campusService.getActivityFeed(actor);
    }
}
