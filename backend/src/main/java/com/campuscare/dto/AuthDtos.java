package com.campuscare.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
    private AuthDtos() {}

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password
    ) {}

    public record RegisterRequest(
            @NotBlank @Size(min = 3, max = 120) String fullName,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 8, max = 100) String password,
            @NotBlank @Size(min = 3, max = 40) String registerNumber,
            Long departmentId,
            Long courseId,
            String semester,
            String phone
    ) {}

    public record RegisterTeacherRequest(
            @NotBlank @Size(min = 3, max = 120) String fullName,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 8, max = 100) String password,
            @NotBlank @Size(min = 3, max = 40) String employeeId,
            String designation,
            Long departmentId,
            String phone,
            @NotBlank String inviteCode
    ) {}

    public record ProfileUpdateRequest(
            @NotBlank @Size(min = 3, max = 120) String fullName,
            String phone,
            String semester
    ) {}

    public record ChangePasswordRequest(
            @NotBlank String currentPassword,
            @NotBlank @Size(min = 8, max = 100) String newPassword
    ) {}

    public record UserSummaryDto(
            Long id,
            String fullName,
            String email,
            String role,
            Long departmentId,
            String departmentName,
            String phone,
            Boolean isActive,
            String registerNumber,
            String courseName,
            String semester,
            String academicYear,
            String attendancePercentage,
            Integer graduationYear,
            String employeeId,
            String designation
    ) {}

    public record AuthResponse(
            String token,
            UserSummaryDto user
    ) {}
}
