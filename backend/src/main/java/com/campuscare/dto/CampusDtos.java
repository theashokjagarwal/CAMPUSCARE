package com.campuscare.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public final class CampusDtos {
    private CampusDtos() {}

    public record TaskRequest(
            @NotBlank String title,
            String description,
            String taskType,
            String priority,
            String dueDate,
            Boolean isCompleted
    ) {}

    public record AnnouncementRequest(
            @NotBlank String title,
            @NotBlank String body,
            String category,
            Long departmentId,
            Boolean isPinned
    ) {}

    public record EventRequest(
            @NotBlank String title,
            String description,
            String eventType,
            String location,
            Long departmentId,
            @NotBlank String startAt,
            String endAt
    ) {}

    public record ResourceRequest(
            @NotBlank String title,
            String description,
            String resourceType,
            Long subjectId,
            Long departmentId,
            String externalUrl
    ) {}

    public record MessageRequest(
            @NotNull Long recipientId,
            Long complaintId,
            String subject,
            @NotBlank String body
    ) {}

    public record BalanceRequest(
            @NotNull Long studentUserId,
            @NotBlank String title,
            String description,
            @NotNull BigDecimal amount,
            LocalDate dueDate,
            String status
    ) {}

    public record PreferenceRequest(
            String widgetOrder,
            String hiddenWidgets,
            String shortcutsJson
    ) {}

    public record DirectoryItemDto(
            Long id,
            String fullName,
            String email,
            String role,
            String departmentName,
            String phone,
            String designation,
            String officeRoom,
            String cabinHours
    ) {}

    public record MessageDto(
            Long id,
            Long senderId,
            String senderName,
            String senderRole,
            Long recipientId,
            String recipientName,
            Long complaintId,
            String subject,
            String body,
            Boolean isRead,
            Instant createdAt
    ) {}
}
