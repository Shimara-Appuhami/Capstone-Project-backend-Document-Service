package com.ijse.eca.documentservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ijse.eca.documentservice.domain.StudentDocument;

import java.util.List;
import java.util.UUID;

public interface StudentDocumentRepository extends JpaRepository<StudentDocument, UUID> {
    List<StudentDocument> findAllByOrderByUploadedAtDesc();

    List<StudentDocument> findByStudentIdOrderByUploadedAtDesc(Long studentId);
}
