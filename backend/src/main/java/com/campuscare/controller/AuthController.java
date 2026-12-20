package com.campuscare.controller;

import com.campuscare.dto.AuthDtos.*;
import com.campuscare.repository.ComplaintCategoryRepository;
import com.campuscare.repository.CourseRepository;
import com.campuscare.repository.DepartmentRepository;
import com.campuscare.security.UserPrincipal;
import com.campuscare.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class AuthController {

    private final AuthService authService;
    private final DepartmentRepository deptRepo;
    private final CourseRepository courseRepo;
    private final ComplaintCategoryRepository catRepo;

    public AuthController(AuthService authService, DepartmentRepository deptRepo,
                          CourseRepository courseRepo, ComplaintCategoryRepository catRepo) {
        this.authService = authService;
        this.deptRepo = deptRepo;
        this.courseRepo = courseRepo;
        this.catRepo = catRepo;
    }

    @GetMapping("/api/public/metadata")
    public Map<String, Object> publicMetadata() {
        return Map.of(
                "departments", deptRepo.findByIsActiveTrueOrderByNameAsc(),
                "courses", courseRepo.findByIsActiveTrueOrderByNameAsc(),
                "categories", catRepo.findByIsActiveTrueOrderByNameAsc()
        );
    }

    @PostMapping("/api/auth/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }

    @PostMapping("/api/auth/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest req) {
        return ResponseEntity.ok(authService.registerStudent(req));
    }

    @PostMapping("/api/auth/register-teacher")
    public ResponseEntity<AuthResponse> registerTeacher(@Valid @RequestBody RegisterTeacherRequest req) {
        return ResponseEntity.ok(authService.registerTeacher(req));
    }

    @GetMapping("/api/auth/me")
    public UserSummaryDto me(@AuthenticationPrincipal UserPrincipal principal) {
        return authService.getMe(principal.getId());
    }

    @PutMapping("/api/auth/profile")
    public UserSummaryDto updateProfile(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ProfileUpdateRequest req) {
        return authService.updateProfile(principal.getId(), req);
    }

    @PostMapping("/api/auth/change-password")
    public Map<String, String> changePassword(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ChangePasswordRequest req) {
        authService.changePassword(principal.getId(), req);
        return Map.of("message", "Password changed successfully.");
    }
}
