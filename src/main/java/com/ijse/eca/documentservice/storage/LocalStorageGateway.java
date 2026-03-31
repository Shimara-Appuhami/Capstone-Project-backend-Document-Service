package com.ijse.eca.documentservice.storage;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.ijse.eca.documentservice.config.StorageProperties;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Component
@ConditionalOnProperty(prefix = "app.storage", name = "mode", havingValue = "local")
public class LocalStorageGateway implements StorageGateway {

    private final Path root;

    public LocalStorageGateway(StorageProperties properties) {
        this.root = Path.of(properties.getLocalDirectory()).toAbsolutePath().normalize();
    }

    @Override
    public StoredObjectInfo store(MultipartFile file) throws IOException {
        Files.createDirectories(root);
        String objectKey = UUID.randomUUID() + "-" + sanitize(file.getOriginalFilename());
        Path target = root.resolve(objectKey);
        Files.write(target, file.getBytes());
        String contentType = file.getContentType() == null ? "application/octet-stream" : file.getContentType();
        return new StoredObjectInfo(objectKey, "/api/documents/objects/" + objectKey, contentType);
    }

    @Override
    public DownloadedObject load(String objectKey) throws IOException {
        Path source = root.resolve(objectKey).normalize();
        return new DownloadedObject(Files.readAllBytes(source), Files.probeContentType(source));
    }

    @Override
    public void delete(String objectKey) throws IOException {
        Path target = root.resolve(objectKey).normalize();
        Files.deleteIfExists(target);
    }

    private String sanitize(String fileName) {
        return fileName == null ? "file" : fileName.replaceAll("[^a-zA-Z0-9._-]", "-");
    }
}
