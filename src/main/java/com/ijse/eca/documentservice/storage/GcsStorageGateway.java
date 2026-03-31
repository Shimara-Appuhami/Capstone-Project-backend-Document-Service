package com.ijse.eca.documentservice.storage;

import com.google.cloud.storage.Blob;
import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageException;
import com.google.cloud.storage.StorageOptions;
import com.ijse.eca.documentservice.config.StorageProperties;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.UUID;

@Component
@ConditionalOnProperty(prefix = "app.storage", name = "mode", havingValue = "gcs", matchIfMissing = true)
public class GcsStorageGateway implements StorageGateway {

    private final Storage storage;
    private final String bucket;

    public GcsStorageGateway(StorageProperties properties) {
        this.storage = StorageOptions.getDefaultInstance().getService();
        this.bucket = properties.getBucket();
    }

    @Override
    public StoredObjectInfo store(MultipartFile file) throws IOException {
        String objectKey = UUID.randomUUID() + "-" + sanitize(file.getOriginalFilename());
        String contentType = file.getContentType() == null ? "application/octet-stream" : file.getContentType();
        BlobInfo blobInfo = BlobInfo.newBuilder(bucket, objectKey)
                .setContentType(contentType)
                .build();
        storage.create(blobInfo, file.getBytes());
        String accessUrl = "https://storage.googleapis.com/" + bucket + "/" + objectKey;
        return new StoredObjectInfo(objectKey, accessUrl, contentType);
    }

    @Override
    public DownloadedObject load(String objectKey) throws IOException {
        try {
            Blob blob = storage.get(BlobId.of(bucket, objectKey));
            if (blob == null) {
                throw new FileNotFoundException("Object not found: " + objectKey);
            }
            return new DownloadedObject(blob.getContent(), blob.getContentType());
        } catch (StorageException exception) {
            throw new IOException("Failed to read object from Google Cloud Storage", exception);
        }
    }

    @Override
    public void delete(String objectKey) throws IOException {
        try {
            storage.delete(BlobId.of(bucket, objectKey));
        } catch (StorageException exception) {
            throw new IOException("Failed to delete object from Google Cloud Storage", exception);
        }
    }

    private String sanitize(String fileName) {
        return fileName == null ? "file" : fileName.replaceAll("[^a-zA-Z0-9._-]", "-");
    }
}
