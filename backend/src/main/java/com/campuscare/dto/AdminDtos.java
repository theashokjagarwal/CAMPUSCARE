package com.campuscare.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AdminDtos {
    private AdminDtos() {}

    public record CreateUserRequest(
            @NotBlank @Size(min = 3, max = 120) String fullName,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 8, max = 100) String password,
            @NotBlank String role,
            Long departmentId,
            Long courseId,
            String phone,
            String registerNumber,
            String semester,
            String employeeId,
            String designation
    ) {}

    public record UpdateUserRequest(
            @NotBlank @Size(min = 3, max = 120) String fullName,
            String role,
            Long departmentId,
            String phone,
            Boolean isActive
    ) {}

    public record DepartmentRequest(
            @NotBlank @Size(max = 20) String code,
            @NotBlank @Size(max = 120) String name,
            String description,
            String email,
            String phone,
            String building,
            Long headUserId,
            Boolean isActive
    ) {}

    public record CategoryRequest(
            @NotBlank @Size(max = 80) String name,
            String description,
            String defaultPriority,
            @Min(1) Integer defaultSlaHours,
            String keywords,
            Boolean isActive
    ) {}

    public record SettingUpdateRequest(
            @NotBlank String settingValue
    ) {}
}
