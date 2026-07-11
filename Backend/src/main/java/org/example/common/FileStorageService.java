package org.example.common;

import org.example.exceptions.InvalidRequestException;
import org.example.security.encryption.FileEncryptionUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path uploadPath = Paths.get("uploads/messages");
    private final FileEncryptionUtil fileEncryptionUtil;

    public FileStorageService(@Value("${app.encryption.file-key}") String fileKey) {
        this.fileEncryptionUtil = new FileEncryptionUtil(fileKey);
    }

    public String storeFile(MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                throw new InvalidRequestException("File cannot be empty.");
            }

            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String storedFileName = UUID.randomUUID() + ".enc";
            Path targetLocation = uploadPath.resolve(storedFileName).normalize();

            if (!targetLocation.startsWith(uploadPath.normalize())) {
                throw new InvalidRequestException("Invalid file path.");
            }

            byte[] encryptedBytes = fileEncryptionUtil.encrypt(file.getBytes());
            Files.write(targetLocation, encryptedBytes);

            return storedFileName;
        } catch (IOException e) {
            throw new RuntimeException("Could not store encrypted file.", e);
        }
    }

    public String storeProfilePicture(MultipartFile file, Long userId) {
        try {
            if (file == null || file.isEmpty()) {
                throw new InvalidRequestException("Profile picture cannot be empty.");
            }

            String originalFilename = file.getOriginalFilename();
            String extension = "";

            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            String filename = "user_" + userId + "_profile" + extension;

            Path uploadPath = Paths.get("uploads/profile-pictures");

            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            Path filePath = uploadPath.resolve(filename);

            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            return "/uploads/profile-pictures/" + filename;

        } catch (IOException e) {
            throw new RuntimeException("Could not store profile picture", e);
        }
    }

    public void deleteProfilePicture(String profilePictureUrl) {
        if (profilePictureUrl == null || profilePictureUrl.isBlank()) {
            return;
        }

        String marker = "/uploads/profile-pictures/";
        String filename = profilePictureUrl;
        int markerIndex = filename.indexOf(marker);
        if (markerIndex >= 0) {
            filename = filename.substring(markerIndex + marker.length());
        }

        filename = Paths.get(filename).getFileName().toString();
        Path profileUploadPath = Paths.get("uploads/profile-pictures");
        Path filePath = profileUploadPath.resolve(filename).normalize();

        if (!filePath.startsWith(profileUploadPath.normalize())) {
            throw new InvalidRequestException("Invalid profile picture path.");
        }

        try {
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            throw new RuntimeException("Could not delete profile picture.", e);
        }
    }

    public byte[] loadAndDecryptFile(String storedFileName) {
        try {
            Path filePath = uploadPath.resolve(storedFileName).normalize();

            if (!filePath.startsWith(uploadPath.normalize())) {
                throw new InvalidRequestException("Invalid file path.");
            }

            byte[] encryptedBytes = Files.readAllBytes(filePath);
            return fileEncryptionUtil.decrypt(encryptedBytes);
        } catch (IOException e) {
            throw new RuntimeException("Could not read encrypted file.", e);
        }
    }

    public void deleteFile(String storedFileName) {
        try {
            Path filePath = uploadPath.resolve(storedFileName).normalize();

            if (!filePath.startsWith(uploadPath.normalize())) {
                throw new InvalidRequestException("Invalid file path.");
            }

            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            throw new RuntimeException("Could not delete file.", e);
        }
    }
}
