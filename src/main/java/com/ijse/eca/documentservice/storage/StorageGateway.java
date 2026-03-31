package com.ijse.eca.documentservice.storage;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface StorageGateway {

    StoredObjectInfo store(MultipartFile file) throws IOException;

    DownloadedObject load(String objectKey) throws IOException;

    void delete(String objectKey) throws IOException;
}
