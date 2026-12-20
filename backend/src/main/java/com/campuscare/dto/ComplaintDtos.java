package com.campuscare.dto;

import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;

public final class ComplaintDtos {
    private ComplaintDtos() {}

    public record TriageRequest(
            String title,
            String description
    ) {}

    public record DuplicateMatchDto(
            Long id,
            String complaintCode,
            String title,
            String status,
            double similarity
    ) {}

    public record TriageResponse(
            String suggestedCategory,
            String suggestedPriority,
            List<DuplicateMatchDto> similarComplaints
    ) {}

    public record CreateComplaintRequest(
            @NotBlank @Size(min = 5, max = 180) String title,
            @NotBlank @Size(min = 10, max = 4000) String description,
            @NotNull Long categoryId,
            Long departmentId,
            String priority,
            Boolean isAnonymous
    ) {}

    public record AssignRequest(
            @NotNull Long departmentId,
            Long teacherId,
            String notes
    ) {}

    public record StatusUpdateRequest(
            @NotBlank String status,
            @Size(max = 2000) String comment,
            Boolean isInternal,
            String priority
    ) {}

    public record ReopenRequest(
            @NotBlank @Size(min = 5, max = 500) String reason
    ) {}

    public record FeedbackRequest(
            @NotNull @Min(1) @Max(5) Integer rating,
            @Size(max = 1000) String comment
    ) {}

    public record AttachmentDto(
            Long id,
            String originalFilename,
            String contentType,
            Long fileSizeBytes,
            Instant createdAt
    ) {}

    public record HistoryDto(
            Long id,
            String oldStatus,
            String newStatus,
            String actionType,
            String comment,
            Boolean isInternal,
            String changedByName,
            String changedByRole,
            Instant createdAt
    ) {}

    public record FeedbackDto(
            Integer rating,
            String comment,
            Instant createdAt
    ) {}

    public record ComplaintDto(
            Long id,
            String complaintCode,
            String title,
            String description,
            Long categoryId,
            String categoryName,
            Long departmentId,
            String departmentName,
            String priority,
            String suggestedCategory,
            String suggestedPriority,
            String status,
            Boolean isAnonymous,
            Boolean isEscalated,
            String escalationReason,
            String studentName,
            String studentEmail,
            String studentRegisterNo,
            Long assignedTeacherId,
            String assignedTeacherName,
            Instant dueAt,
            Instant resolvedAt,
            Instant closedAt,
            String resolutionSummary,
            String reopenReason,
            Integer reopenCount,
            Instant createdAt,
            Instant updatedAt,
            List<AttachmentDto> attachments,
            List<HistoryDto> history,
            FeedbackDto feedback
    ) {}
}
