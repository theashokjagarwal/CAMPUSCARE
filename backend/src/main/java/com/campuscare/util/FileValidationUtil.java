package com.campuscare.util;

import com.campuscare.exception.BadRequestException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

/**
 * Validates and safely stores uploaded files outside the public web root
 * using UUID filenames to block path traversal and executable uploads.
 */
public final class FileValidationUtil {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "pdf", "png", "jpg", "jpeg", "webp", "txt", "doc", "docx"
    );

    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
            "application/pdf",
            "image/png",
            "image/jpeg",
            "image/webp",
            "text/plain",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );

    private FileValidationUtil() {}

    public record StoredFileInfo(String originalName, String storedName, String storagePath, String contentType, long size) {}

    public static StoredFileInfo validateAndSave(MultipartFile file, String uploadDir, long maxBytes) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Uploaded file is empty.");
        }
        if (file.getSize() > maxBytes) {
            throw new BadRequestException("File size exceeds limit of " + (maxBytes / (1024 * 1024)) + " MB.");
        }

        String originalName = Paths.get(file.getOriginalFilename() == null ? "file" : file.getOriginalFilename())
                .getFileName().toString().replaceAll("[^A-Za-z0-9._-]", "_");

        int dot = originalName.lastIndexOf('.');
        String ext = (dot >= 0 && dot < originalName.length() - 1)
                ? originalName.substring(dot + 1).toLowerCase()
                : "";

        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new BadRequestException("File type not allowed. Permitted: PDF, PNG, JPG, WEBP, TXT, DOC, DOCX.");
        }

        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase();
        if (!contentType.isEmpty() && !ALLOWED_MIME_TYPES.contains(contentType)) {
            throw new BadRequestException("Unsupported file MIME type: " + contentType);
        }

        String storedName = UUID.randomUUID() + "." + ext;
        Path dirPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        Path targetPath = dirPath.resolve(storedName).normalize();

        // Path traversal safety check
        if (!targetPath.startsWith(dirPath)) {
            throw new BadRequestException("Invalid upload destination path.");
        }

        try {
            Files.createDirectories(dirPath);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new BadRequestException("Failed to store uploaded file securely.");
        }

        return new StoredFileInfo(
                originalName,
                storedName,
                targetPath.toString(),
                contentType.isEmpty() ? "application/octet-stream" : contentType,
                file.getSize()
        );
    }
}
