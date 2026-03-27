package com.todo.backend.service;

import com.todo.backend.entity.DriveFile;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class DriveStorageService {
    private final Path storageRoot;

    public DriveStorageService(@Value("${app.storage.root:uploads}") String storageRoot) throws IOException {
        this.storageRoot = Paths.get(storageRoot).toAbsolutePath().normalize().resolve("drive");
        Files.createDirectories(this.storageRoot);
    }

    public String store(MultipartFile file) throws IOException {
        String storedName = UUID.randomUUID() + "-" + sanitize(file.getOriginalFilename());
        Path target = storageRoot.resolve(storedName);
        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, target, StandardCopyOption.REPLACE_EXISTING);
        }
        return storedName;
    }

    public Path resolve(DriveFile file) {
        return storageRoot.resolve(file.getStoredName()).normalize();
    }

    public void delete(DriveFile file) throws IOException {
        Path target = resolve(file);
        Files.deleteIfExists(target);
    }

    private String sanitize(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return "file";
        }
        return fileName.replaceAll("[\\\\/:*?\"<>|]", "_");
    }
}
