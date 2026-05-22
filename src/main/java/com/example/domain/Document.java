package com.example.domain;

import java.time.LocalDate;

public class Document {
    public enum Type { LEASE, AMENDMENT, SIGNED_COPY, RENEWAL, OTHER }

    private Long id;
    private Long leaseId;
    private Type documentType = Type.OTHER;
    private String fileName;
    private LocalDate uploadDate;
    private String documentPath;
    private long fileSize;

    public Document() {
        this.uploadDate = LocalDate.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getLeaseId() { return leaseId; }
    public void setLeaseId(Long leaseId) { this.leaseId = leaseId; }
    public Type getDocumentType() { return documentType; }
    public void setDocumentType(Type documentType) { this.documentType = documentType; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public LocalDate getUploadDate() { return uploadDate; }
    public void setUploadDate(LocalDate uploadDate) { this.uploadDate = uploadDate; }
    public String getDocumentPath() { return documentPath; }
    public void setDocumentPath(String documentPath) { this.documentPath = documentPath; }
    public long getFileSize() { return fileSize; }
    public void setFileSize(long fileSize) { this.fileSize = fileSize; }
}
