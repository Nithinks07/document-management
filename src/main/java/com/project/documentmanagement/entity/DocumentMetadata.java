package com.project.documentmanagement.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "document_metadata")
public class DocumentMetadata {

    @Id
    private String id;

    private String name;

    @Column(name = "file_path")
    private String filePath;

    @Column(name = "document_type")
    private String documentType;

    private int version;

    @Column(name = "employee_id")
    private String employeeId;

    @Column(name = "created_at")
    private long createdAt;

    @Column(name = "expiry_at")
    private long expiryAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getDocumentType() { return documentType; }
    public void setDocumentType(String documentType) { this.documentType = documentType; }

    public int getVersion() { return version; }
    public void setVersion(int version) { this.version = version; }

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getExpiryAt() { return expiryAt; }
    public void setExpiryAt(long expiryAt) { this.expiryAt = expiryAt; }
}