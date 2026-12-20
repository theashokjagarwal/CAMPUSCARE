package com.campuscare.controller;

import com.campuscare.dto.AdminDtos.*;
import com.campuscare.dto.AuthDtos.UserSummaryDto;
import com.campuscare.entity.*;
import com.campuscare.security.UserPrincipal;
import com.campuscare.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/users")
    public List<UserSummaryDto> listUsers(@RequestParam(required = false) String role) {
        return adminService.listUsers(role);
    }

    @PostMapping("/users")
    public UserSummaryDto createUser(@Valid @RequestBody CreateUserRequest req, @AuthenticationPrincipal UserPrincipal actor) {
        return adminService.createUser(req, actor);
    }

    @PutMapping("/users/{id}")
    public UserSummaryDto updateUser(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest req, @AuthenticationPrincipal UserPrincipal actor) {
        return adminService.updateUser(id, req, actor);
    }

    @GetMapping("/departments")
    public List<Department> listDepartments() {
        return adminService.listDepartments();
    }

    @PostMapping("/departments")
    public Department createDepartment(@Valid @RequestBody DepartmentRequest req, @AuthenticationPrincipal UserPrincipal actor) {
        return adminService.saveDepartment(null, req, actor);
    }

    @PutMapping("/departments/{id}")
    public Department updateDepartment(@PathVariable Long id, @Valid @RequestBody DepartmentRequest req, @AuthenticationPrincipal UserPrincipal actor) {
        return adminService.saveDepartment(id, req, actor);
    }

    @GetMapping("/categories")
    public List<ComplaintCategory> listCategories() {
        return adminService.listCategories();
    }

    @PostMapping("/categories")
    public ComplaintCategory createCategory(@Valid @RequestBody CategoryRequest req, @AuthenticationPrincipal UserPrincipal actor) {
        return adminService.saveCategory(null, req, actor);
    }

    @PutMapping("/categories/{id}")
    public ComplaintCategory updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest req, @AuthenticationPrincipal UserPrincipal actor) {
        return adminService.saveCategory(id, req, actor);
    }

    @GetMapping("/analytics")
    public Map<String, Object> analytics() {
        return adminService.getAnalytics();
    }

    @GetMapping("/reports/csv")
    public ResponseEntity<byte[]> exportCsv() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"campuscare-report.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(adminService.exportCsv());
    }

    @GetMapping("/reports/pdf")
    public ResponseEntity<byte[]> exportPdf() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"campuscare-report.pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(adminService.exportPdf());
    }

    @GetMapping("/audit-logs")
    public List<AuditLog> auditLogs() {
        return adminService.getAuditLogs();
    }

    @GetMapping("/settings")
    public List<SystemSetting> settings() {
        return adminService.getSettings();
    }

    @PutMapping("/settings/{key}")
    public SystemSetting updateSetting(@PathVariable String key, @Valid @RequestBody SettingUpdateRequest req, @AuthenticationPrincipal UserPrincipal actor) {
        return adminService.updateSetting(key, req.settingValue(), actor);
    }
}
