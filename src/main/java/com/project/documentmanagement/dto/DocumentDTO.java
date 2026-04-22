package com.project.documentmanagement.dto;

public class DocumentDTO {

    public String documentId;
    public String documentType;
    public String filePath;
    public String empId;
    public String name;

    public DocumentDTO(String documentId, String documentType, String filePath, String empId, String name) {
        this.documentId = documentId;
        this.documentType = documentType;
        this.filePath = filePath;
        this.empId = empId;
        this.name = name;
    }
}