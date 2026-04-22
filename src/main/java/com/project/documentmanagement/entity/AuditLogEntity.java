package com.project.documentmanagement.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "document_audit_logs")
public class AuditLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String action;

    @Column(name = "document_id")
    private String documentId;

    @Column(name = "employee_id")
    private String employeeId;

    @Column(name = "performed_by")
    private String performedBy;

    @Column(name = "timestamp")
    private LocalDateTime timestamp;

    // getters & setters
    public Long getId() { return id; }
    public String getAction() { return action; }
    public String getDocumentId() { return documentId; }
    public String getEmployeeId() { return employeeId; }
    public String getPerformedBy() { return performedBy; }
    public LocalDateTime getTimestamp() { return timestamp; }

    public void setId(Long id) { this.id = id; }
    public void setAction(String action) { this.action = action; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public void setPerformedBy(String performedBy) { this.performedBy = performedBy; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}