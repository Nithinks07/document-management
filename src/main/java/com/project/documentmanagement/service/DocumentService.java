package com.project.documentmanagement.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import com.project.documentmanagement.entity.AuditLogEntity;
import com.project.documentmanagement.entity.DocumentMetadata;
import com.project.documentmanagement.repository.AuditLogRepository;
import com.project.documentmanagement.repository.DocumentMetadataRepository;
import com.project.documentmanagement.repository.DocumentRepository;

import com.hrms.db.entities.Document;
import com.hrms.db.entities.Employee;

@Service
public class DocumentService {

    private static final long ONE_MINUTE = 60 * 1000;
    private static final long EXPIRY_WINDOW = 10 * ONE_MINUTE;
    private static final long DEFAULT_EXPIRY = 20 * ONE_MINUTE;

    @Autowired
    private DocumentRepository repo;

    @Autowired
    private DocumentMetadataRepository metadataRepo;

    @Autowired
    private AuditLogRepository auditLogRepo;

    public int getVersionByFilePath(String filePath) {
        DocumentMetadata meta = metadataRepo.findByFilePath(filePath);
        return (meta != null) ? meta.getVersion() : 0;
    }

    public Document save(Document doc) {
        return repo.save(doc);
    }

    public List<Document> getAll() {
        return repo.findAll();
    }

    public List<Document> getByEmployeeId(String empId) {
        return repo.findByEmployeeEmpId(empId);
    }

    public Document getById(String id) {
        return repo.findById(id).orElse(null);
    }

    public DocumentMetadata getMetadataById(String id) {
        return metadataRepo.findById(id).orElse(null);
    }

    public List<DocumentMetadata> getMetadataByEmployeeId(String empId) {
        return metadataRepo.findByEmployeeId(empId);
    }

    public List<DocumentMetadata> getAllMetadataForHR(String hrEmpId) {
        List<DocumentMetadata> docs = metadataRepo.findAll();
        docs.sort(Comparator
                .comparing((DocumentMetadata doc) -> !doc.getEmployeeId().equals(hrEmpId))
                .thenComparing(DocumentMetadata::getEmployeeId)
                .thenComparing(DocumentMetadata::getName));
        return docs;
    }

    public void delete(String id) {
        Document doc = getById(id);
        DocumentMetadata meta = getMetadataById(id);
        String employeeId = null;

        if (doc != null && doc.getEmployee() != null) {
            employeeId = doc.getEmployee().getEmpId();
            repo.deleteById(id);
        }

        if (meta != null) {
            employeeId = meta.getEmployeeId();
            metadataRepo.deleteById(id);
        }

        if (employeeId != null) {
            logAction("DELETE", id, employeeId, employeeId);
        }
    }

    public List<Document> getAllForHR(String hrEmpId) {
        List<Document> docs = repo.findAll();
        docs.sort((d1, d2) -> {
            String emp1 = d1.getEmployee().getEmpId();
            String emp2 = d2.getEmployee().getEmpId();

            if (emp1.equals(hrEmpId) && !emp2.equals(hrEmpId)) return -1;
            if (!emp1.equals(hrEmpId) && emp2.equals(hrEmpId)) return 1;

            return emp1.compareTo(emp2);
        });
        return docs;
    }

    public String upload(MultipartFile file, String empId, String type, String performedBy) {
        try {
            String auditPerformer = (performedBy == null || performedBy.isBlank()) ? empId : performedBy;
            String originalName = file.getOriginalFilename();
            if (originalName == null || originalName.isBlank()) {
                return "Upload failed: original filename is missing";
            }

            String baseDir = System.getProperty("user.dir");
            if (baseDir.contains("target")) {
                baseDir = baseDir.substring(0, baseDir.indexOf("target"));
            }

            String uploadDir = baseDir + File.separator + "uploads" + File.separator + empId + File.separator;
            File folder = new File(uploadDir);
            if (!folder.exists()) {
                folder.mkdirs();
            }

            List<DocumentMetadata> existing = metadataRepo.findByEmployeeIdAndName(empId, originalName);
            int version = existing.size() + 1;
            String action = existing.isEmpty() ? "UPLOAD" : "UPDATE";

            String documentId = UUID.randomUUID().toString();
            String safeOriginalName = originalName.replaceAll("\\s+", "_");
            String storedFileName = UUID.randomUUID() + "_" + safeOriginalName;
            String relativePath = "uploads/" + empId + "/" + storedFileName;
            String fullPath = uploadDir + storedFileName;

            file.transferTo(new File(fullPath));

            long now = System.currentTimeMillis();
            DocumentMetadata meta = new DocumentMetadata();
            meta.setId(documentId);
            meta.setName(originalName);
            meta.setFilePath(relativePath);
            meta.setDocumentType(type);
            meta.setVersion(version);
            meta.setEmployeeId(empId);
            meta.setCreatedAt(now);
            meta.setExpiryAt(now + DEFAULT_EXPIRY);
            metadataRepo.save(meta);

            Document doc = new Document();
            doc.setDocumentId(documentId);
            doc.setDocumentType(type);
            doc.setFilePath(relativePath);
            doc.setUploadDate(LocalDate.now());
            doc.setVerificationStatus("PENDING");

            Employee emp = new Employee();
            emp.setEmpId(empId);
            doc.setEmployee(emp);
            repo.save(doc);

            logAction(action, documentId, empId, auditPerformer);

            return "Upload successful (v" + version + ")";
        } catch (Exception e) {
            e.printStackTrace();
            return "Upload failed: " + e.getMessage();
        }
    }

    public void logAction(String action, String documentId, String employeeId, String performedBy) {
        AuditLogEntity log = new AuditLogEntity();
        log.setAction(action);
        log.setDocumentId(documentId);
        log.setEmployeeId(employeeId);
        log.setPerformedBy(performedBy);
        log.setTimestamp(LocalDateTime.now());
        auditLogRepo.save(log);
    }

    public List<DocumentMetadata> search(String keyword, String role, String requesterId) {
        String normalized = keyword.toUpperCase();

        if (normalized.equals("RESUME")) {
            normalized = "OTHER";
        } else if (normalized.equals("SALARY")) {
            normalized = "PAYSLIP";
        } else if (normalized.equals("ID")) {
            normalized = "ID_PROOF";
        }

        if ("HR".equalsIgnoreCase(role)) {
            return metadataRepo.findByDocumentTypeContainingIgnoreCaseOrNameContainingIgnoreCase(
                    normalized,
                    keyword
            );
        }

        return metadataRepo.findByEmployeeIdAndDocumentTypeContainingIgnoreCaseOrEmployeeIdAndNameContainingIgnoreCase(
                requesterId,
                normalized,
                requesterId,
                keyword
        );
    }

    public List<AuditLogEntity> getLogs(String role, String requesterId) {
        if ("HR".equalsIgnoreCase(role)) {
            return auditLogRepo.findAll();
        }
        return auditLogRepo.findByEmployeeId(requesterId);
    }

    public List<DocumentMetadata> getExpiringDocs(String role, String requesterId) {
        long now = System.currentTimeMillis();
        long limit = now + EXPIRY_WINDOW;

        if ("HR".equalsIgnoreCase(role)) {
            return metadataRepo.findByExpiryAtBetween(now, limit);
        }

        return metadataRepo.findByEmployeeIdAndExpiryAtBetween(requesterId, now, limit);
    }

    public String resolveFilePath(String documentId) {
        Document doc = getById(documentId);
        if (doc != null) {
            return doc.getFilePath();
        }

        DocumentMetadata meta = getMetadataById(documentId);
        return meta != null ? meta.getFilePath() : null;
    }

    public void logDownload(String documentId, String requesterId) {
        Document doc = getById(documentId);
        if (doc != null && doc.getEmployee() != null) {
            logAction("DOWNLOAD", doc.getDocumentId(), doc.getEmployee().getEmpId(), requesterId);
            return;
        }

        DocumentMetadata meta = getMetadataById(documentId);
        if (meta != null) {
            logAction("DOWNLOAD", meta.getId(), meta.getEmployeeId(), requesterId);
        }
    }
}
