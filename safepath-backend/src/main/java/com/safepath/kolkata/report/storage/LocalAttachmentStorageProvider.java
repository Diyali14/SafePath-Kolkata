package com.safepath.kolkata.report.storage;

import com.safepath.kolkata.common.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

@Component
public class LocalAttachmentStorageProvider implements AttachmentStorageProvider {

    private static final Logger log = LoggerFactory.getLogger(LocalAttachmentStorageProvider.class);
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".webp");

    private final Path storageDirectory;

    public LocalAttachmentStorageProvider(
            @Value("${safepath.storage.local-dir:./uploads}") String uploadDir) {
        this.storageDirectory = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.storageDirectory);
        } catch (IOException e) {
            log.error("Could not create local storage upload directory: {}", this.storageDirectory, e);
        }
    }

    @Override
    public String storeAttachment(byte[] content, String originalFilename, String contentType) {
        if (content == null || content.length == 0) {
            throw new ValidationException("Attachment file content is empty");
        }

        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        }

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new ValidationException("Unsupported file type. Only JPEG, PNG, and WebP images are allowed.");
        }

        String safeFileName = UUID.randomUUID() + extension;
        Path targetPath = this.storageDirectory.resolve(safeFileName);

        try {
            Files.write(targetPath, content);
            return safeFileName;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to store report attachment", e);
        }
    }

    @Override
    public byte[] loadAttachment(String fileReference) {
        Path targetPath = this.storageDirectory.resolve(fileReference).normalize();
        if (!targetPath.startsWith(this.storageDirectory)) {
            throw new SecurityException("Path traversal attempt detected");
        }
        try {
            return Files.readAllBytes(targetPath);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read report attachment", e);
        }
    }

    @Override
    public void deleteAttachment(String fileReference) {
        Path targetPath = this.storageDirectory.resolve(fileReference).normalize();
        if (targetPath.startsWith(this.storageDirectory)) {
            try {
                Files.deleteIfExists(targetPath);
            } catch (IOException ignored) {
            }
        }
    }
}
