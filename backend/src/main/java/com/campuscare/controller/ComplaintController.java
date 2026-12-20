package com.campuscare.controller;

import com.campuscare.dto.ComplaintDtos.*;
import com.campuscare.security.UserPrincipal;
import com.campuscare.service.ComplaintService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @PostMapping("/triage")
    public TriageResponse triage(@RequestBody TriageRequest req) {
        return complaintService.triageHint(req);
    }

    @PostMapping
    public ResponseEntity<ComplaintDto> create(
            @AuthenticationPrincipal UserPrincipal actor,
            @Valid @RequestBody CreateComplaintRequest req) {
        return ResponseEntity.ok(complaintService.createComplaint(actor, req));
    }

    @GetMapping
    public List<ComplaintDto> list(
            @AuthenticationPrincipal UserPrincipal actor,
            @RequestParam(required = false) String scope,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String q) {
        return complaintService.listForUser(actor, scope, status, priority, q);
    }

    @GetMapping("/{id}")
    public ComplaintDto detail(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal actor) {
        return complaintService.getDetail(id, actor);
    }

    @PostMapping("/{id}/assign")
    public ComplaintDto assign(
            @PathVariable Long id,
            @Valid @RequestBody AssignRequest req,
            @AuthenticationPrincipal UserPrincipal actor) {
        return complaintService.assignComplaint(id, req, actor);
    }

    @PatchMapping("/{id}/status")
    public ComplaintDto updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest req,
            @AuthenticationPrincipal UserPrincipal actor) {
        return complaintService.updateStatus(id, req, actor);
    }

    @PostMapping("/{id}/reopen")
    public ComplaintDto reopen(
            @PathVariable Long id,
            @Valid @RequestBody ReopenRequest req,
            @AuthenticationPrincipal UserPrincipal actor) {
        return complaintService.reopen(id, req, actor);
    }

    @PostMapping("/{id}/feedback")
    public ComplaintDto feedback(
            @PathVariable Long id,
            @Valid @RequestBody FeedbackRequest req,
            @AuthenticationPrincipal UserPrincipal actor) {
        return complaintService.submitFeedback(id, req, actor);
    }

    @PostMapping("/{id}/escalate")
    public ComplaintDto escalate(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body,
            @AuthenticationPrincipal UserPrincipal actor) {
        return complaintService.escalate(id, body != null ? body.get("reason") : null, actor);
    }

    @PostMapping(value = "/{id}/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AttachmentDto uploadAttachment(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserPrincipal actor) {
        return complaintService.uploadAttachment(id, file, actor);
    }

    @GetMapping("/attachments/{attachmentId}")
    public ResponseEntity<byte[]> downloadAttachment(
            @PathVariable Long attachmentId,
            @AuthenticationPrincipal UserPrincipal actor) {
        var file = complaintService.downloadAttachment(attachmentId, actor);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.filename() + "\"")
                .contentType(MediaType.parseMediaType(file.contentType()))
                .body(file.bytes());
    }
}
