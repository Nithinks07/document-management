package com.project.documentmanagement.dto;

public class DocumentResponse {

    private String id;
    private String documentType;
    private String filePath;
    private String empId;
    private String name;
    private int version;

    public DocumentResponse(String id, String documentType, String filePath,
                            String empId, String name, int version) {
        this.id = id;
        this.documentType = documentType;
        this.filePath = filePath;
        this.empId = empId;
        this.name = name;
        this.version = version;
    }

    public String getId() { return id; }
    public String getDocumentId() { return id; }
    public String getDocumentType() { return documentType; }
    public String getFilePath() { return filePath; }
    public String getEmpId() { return empId; }
    public String getName() { return name; }
    public int getVersion() { return version; }
}
