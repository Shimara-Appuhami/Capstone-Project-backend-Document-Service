package com.ijse.eca.documentservice.web;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ijse.eca.documentservice.domain.StudentDocument;
import com.ijse.eca.documentservice.service.StudentDocumentDownload;
import com.ijse.eca.documentservice.service.StudentDocumentService;
import com.ijse.eca.documentservice.storage.DownloadedObject;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
public class StudentDocumentController {

    private final StudentDocumentService service;

    public StudentDocumentController(StudentDocumentService service) {
        this.service = service;
    }

    @GetMapping
    public List<StudentDocument> findAll(@RequestParam(value = "studentId", required = false) Long studentId) {
        return service.findAll(studentId);
    }

    @GetMapping("/{id}")
    public StudentDocument findById(@PathVariable UUID id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentDocument upload(
            @RequestParam("studentId") Long studentId,
            @RequestParam("title") String title,
            @RequestParam("documentType") String documentType,
            @RequestParam(value = "notes", required = false) String notes,
            @RequestParam("file") MultipartFile file
    ) throws IOException {
        return service.upload(studentId, title, documentType, notes, file);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) throws IOException {
        service.delete(id);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable UUID id) throws IOException {
        StudentDocumentDownload documentDownload = service.download(id);
        return buildBinaryResponse(documentDownload.document().getFileName(), documentDownload.downloadedObject());
    }

    @GetMapping("/objects/{objectKey}")
    public ResponseEntity<byte[]> openObject(@PathVariable String objectKey) throws IOException {
        DownloadedObject downloadedObject = service.loadObject(objectKey);
        return buildBinaryResponse(objectKey, downloadedObject);
    }

    private ResponseEntity<byte[]> buildBinaryResponse(String fileName, DownloadedObject downloadedObject) {
        String contentType = downloadedObject.contentType();
        MediaType mediaType = contentType == null ? MediaType.APPLICATION_OCTET_STREAM : MediaType.parseMediaType(contentType);
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline()
                        .filename(fileName)
                        .build()
                        .toString())
                .body(downloadedObject.content());
    }
}
