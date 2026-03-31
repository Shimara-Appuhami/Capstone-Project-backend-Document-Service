package com.ijse.eca.documentservice.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.ijse.eca.documentservice.domain.StudentDocument;
import com.ijse.eca.documentservice.exception.ResourceNotFoundException;
import com.ijse.eca.documentservice.repository.StudentDocumentRepository;
import com.ijse.eca.documentservice.storage.DownloadedObject;
import com.ijse.eca.documentservice.storage.StorageGateway;
import com.ijse.eca.documentservice.storage.StoredObjectInfo;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class StudentDocumentService {

    private final StudentDocumentRepository repository;
    private final StorageGateway storageGateway;

    public StudentDocumentService(StudentDocumentRepository repository, StorageGateway storageGateway) {
        this.repository = repository;
        this.storageGateway = storageGateway;
    }

    @Transactional(readOnly = true)
    public List<StudentDocument> findAll(Long studentId) {
        if (studentId == null) {
            return repository.findAllByOrderByUploadedAtDesc();
        }
        return repository.findByStudentIdOrderByUploadedAtDesc(studentId);
    }

    @Transactional(readOnly = true)
    public StudentDocument findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student document not found: " + id));
    }

    public StudentDocument upload(Long studentId, String title, String documentType, String notes, MultipartFile file) throws IOException {
        StoredObjectInfo storedObject = storageGateway.store(file);
        StudentDocument document = new StudentDocument();
        document.setStudentId(studentId);
        document.setTitle(title);
        document.setDocumentType(documentType);
        document.setNotes(notes);
        document.setFileName(file.getOriginalFilename() == null ? storedObject.objectKey() : file.getOriginalFilename());
        document.setContentType(storedObject.contentType());
        document.setObjectKey(storedObject.objectKey());
        document.setAccessUrl(storedObject.accessUrl());
        return repository.save(document);
    }

    public StudentDocumentDownload download(UUID id) throws IOException {
        StudentDocument document = findById(id);
        DownloadedObject downloadedObject = storageGateway.load(document.getObjectKey());
        return new StudentDocumentDownload(document, downloadedObject);
    }

    public DownloadedObject loadObject(String objectKey) throws IOException {
        return storageGateway.load(objectKey);
    }

    public void delete(UUID id) throws IOException {
        StudentDocument document = findById(id);
        storageGateway.delete(document.getObjectKey());
        repository.delete(document);
    }
}
