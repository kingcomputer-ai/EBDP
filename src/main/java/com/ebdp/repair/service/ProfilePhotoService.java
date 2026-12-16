package com.ebdp.repair.service;

import com.ebdp.repair.entity.User;
import com.ebdp.repair.exception.ResourceNotFoundException;
import com.ebdp.repair.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class ProfilePhotoService {
    private static final long MAX_BYTES = 3L * 1024 * 1024;
    private static final String PUBLIC_PREFIX = "/uploads/media/profile/";
    private final UserRepository userRepository;
    @Value("${app.media.storage-dir:uploads/media}")
    private String mediaStorageDir;

    private Path directory() { return Path.of(mediaStorageDir, "profile").toAbsolutePath().normalize(); }

    public ProfilePhotoService(UserRepository userRepository) { this.userRepository = userRepository; }

    @Transactional
    public void updatePhoto(Long userId, MultipartFile upload) {
        if (upload == null || upload.isEmpty()) throw new IllegalArgumentException("Please choose a photo.");
        if (upload.getSize() > MAX_BYTES) throw new IllegalArgumentException("Photo must be 3 MB or smaller.");
        try {
            byte[] bytes = upload.getBytes();
            String extension;
            if (bytes.length >= 8 && (bytes[0] & 0xff) == 0x89 && bytes[1] == 0x50 && bytes[2] == 0x4e && bytes[3] == 0x47) extension = ".png";
            else if (bytes.length >= 3 && (bytes[0] & 0xff) == 0xff && (bytes[1] & 0xff) == 0xd8 && (bytes[2] & 0xff) == 0xff) extension = ".jpg";
            else throw new IllegalArgumentException("Only PNG and JPEG photos are supported.");
            if (ImageIO.read(new ByteArrayInputStream(bytes)) == null) throw new IllegalArgumentException("Invalid image file.");
            Path directory = directory();
            Files.createDirectories(directory);
            String filename = UUID.randomUUID() + extension;
            Path target = directory.resolve(filename).normalize();
            if (!target.startsWith(directory)) throw new IllegalArgumentException("Invalid photo path.");
            Files.write(target, bytes, StandardOpenOption.CREATE_NEW);
            User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
            String oldPath = user.getProfilePhotoPath();
            user.setProfilePhotoPath(PUBLIC_PREFIX + filename);
            userRepository.save(user);
            if (oldPath != null && oldPath.startsWith(PUBLIC_PREFIX)) {
                Path oldFile = directory.resolve(oldPath.substring(PUBLIC_PREFIX.length())).normalize();
                if (oldFile.startsWith(directory)) Files.deleteIfExists(oldFile);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Could not save profile photo.", ex);
        }
    }
}
