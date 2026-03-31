package com.ijse.eca.documentservice.service;

import com.ijse.eca.documentservice.domain.StudentDocument;
import com.ijse.eca.documentservice.storage.DownloadedObject;

public record StudentDocumentDownload(StudentDocument document, DownloadedObject downloadedObject) {
}
