package com.ebdp.repair.service;

import com.ebdp.repair.entity.Technician;
import com.ebdp.repair.exception.BusinessRuleException;
import com.ebdp.repair.exception.ResourceNotFoundException;
import com.ebdp.repair.repository.TechnicianRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

/**
 * Stores and retrieves private technician verification documents (PDF/PNG/JPEG)
 * and repair-request problem photos outside public web static handlers.
 */
@Service
public class VerificationDocumentService {

    private static final long MAX_BYTES = 3L * 1024 * 1024;
    private final TechnicianRepository technicianRepository;

    @Value("${app.media.storage-dir:uploads/media}")
    private String mediaStorageDir;

    public VerificationDocumentService(TechnicianRepository technicianRepository) {
        this.technicianRepository = technicianRepository;
    }

    private Path verificationDir() {
        return Path.of(mediaStorageDir, "verification").toAbsolutePath().normalize();
    }

    private Path requestImageDir() {
        return Path.of(mediaStorageDir, "requests").toAbsolutePath().normalize();
    }

    @Transactional
    public void uploadVerificationDocument(Long technicianUserId, MultipartFile upload) {
        if (upload == null || upload.isEmpty()) {
            throw new BusinessRuleException("Please choose a verification document (PDF, PNG, or JPEG).");
        }
        if (upload.getSize() > MAX_BYTES) {
            throw new BusinessRuleException("Verification document must be 3 MB or smaller.");
        }
        try {
            byte[] bytes = upload.getBytes();
            String extension = detectAllowedDocumentExtension(bytes);

            Path dir = verificationDir();
            Files.createDirectories(dir);
            String filename = UUID.randomUUID() + extension;
            Path target = dir.resolve(filename).normalize();
            if (!target.startsWith(dir)) {
                throw new BusinessRuleException("Invalid document path.");
            }
            Files.write(target, bytes, StandardOpenOption.CREATE_NEW);

            Technician tech = technicianRepository.findByUserId(technicianUserId)
                    .orElseThrow(() -> new ResourceNotFoundException("Technician profile not found"));
            String oldFilename = tech.getVerificationDocumentPath();
            tech.setVerificationDocumentPath(filename);
            technicianRepository.save(tech);

            if (oldFilename != null && !oldFilename.isBlank()) {
                Path oldFile = dir.resolve(oldFilename).normalize();
                if (oldFile.startsWith(dir)) {
                    Files.deleteIfExists(oldFile);
                }
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Could not store verification document.", ex);
        }
    }

    public StoredFile loadVerificationDocument(Long technicianId) {
        Technician tech = technicianRepository.findById(technicianId)
                .orElseThrow(() -> new ResourceNotFoundException("Technician not found"));
        String filename = tech.getVerificationDocumentPath();
        if (filename == null || filename.isBlank()) {
            throw new ResourceNotFoundException("No verification document uploaded for this technician.");
        }
        Path dir = verificationDir();
        Path file = dir.resolve(filename).normalize();
        if (!file.startsWith(dir) || !Files.isRegularFile(file)) {
            throw new ResourceNotFoundException("Verification document file not found.");
        }
        try {
            byte[] bytes = Files.readAllBytes(file);
            String contentType = filename.endsWith(".pdf") ? "application/pdf"
                    : (filename.endsWith(".png") ? "image/png" : "image/jpeg");
            return new StoredFile(filename, contentType, bytes);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not read verification document.", ex);
        }
    }

    public String saveRequestProblemImage(MultipartFile upload) {
        if (upload == null || upload.isEmpty()) {
            return null;
        }
        if (upload.getSize() > MAX_BYTES) {
            throw new BusinessRuleException("Problem image must be 3 MB or smaller.");
        }
        try {
            byte[] bytes = upload.getBytes();
            String extension = detectImageExtension(bytes);
            if (ImageIO.read(new ByteArrayInputStream(bytes)) == null) {
                throw new BusinessRuleException("Invalid image file.");
            }
            Path dir = requestImageDir();
            Files.createDirectories(dir);
            String filename = UUID.randomUUID() + extension;
            Path target = dir.resolve(filename).normalize();
            if (!target.startsWith(dir)) {
                throw new BusinessRuleException("Invalid image path.");
            }
            Files.write(target, bytes, StandardOpenOption.CREATE_NEW);
            return filename;
        } catch (IOException ex) {
            throw new IllegalStateException("Could not save problem image.", ex);
        }
    }

    public StoredFile loadRequestProblemImage(String filename) {
        if (filename == null || filename.isBlank()) {
            throw new ResourceNotFoundException("No problem image attached.");
        }
        Path dir = requestImageDir();
        Path file = dir.resolve(filename).normalize();
        if (!file.startsWith(dir) || !Files.isRegularFile(file)) {
            throw new ResourceNotFoundException("Problem image file not found.");
        }
        try {
            byte[] bytes = Files.readAllBytes(file);
            String contentType = filename.endsWith(".png") ? "image/png" : "image/jpeg";
            return new StoredFile(filename, contentType, bytes);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not read problem image.", ex);
        }
    }

    private String detectAllowedDocumentExtension(byte[] bytes) throws IOException {
        if (bytes.length >= 4 && bytes[0] == 0x25 && bytes[1] == 0x50 && bytes[2] == 0x44 && bytes[3] == 0x46) {
            return ".pdf";
        }
        String imgExt = detectImageExtension(bytes);
        if (ImageIO.read(new ByteArrayInputStream(bytes)) == null) {
            throw new BusinessRuleException("Invalid image file.");
        }
        return imgExt;
    }

    private String detectImageExtension(byte[] bytes) {
        if (bytes.length >= 8 && (bytes[0] & 0xff) == 0x89 && bytes[1] == 0x50 && bytes[2] == 0x4e && bytes[3] == 0x47) {
            return ".png";
        }
        if (bytes.length >= 3 && (bytes[0] & 0xff) == 0xff && (bytes[1] & 0xff) == 0xd8 && (bytes[2] & 0xff) == 0xff) {
            return ".jpg";
        }
        throw new BusinessRuleException("Only PNG, JPEG, or PDF files are supported.");
    }

    public record StoredFile(String filename, String contentType, byte[] bytes) {}
}

