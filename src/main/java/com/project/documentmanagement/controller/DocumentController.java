package com.project.documentmanagement.controller;

import java.nio.file.Files;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.project.documentmanagement.dto.DocumentResponse;
import com.project.documentmanagement.entity.AuditLogEntity;
import com.project.documentmanagement.entity.DocumentMetadata;
import com.project.documentmanagement.service.DocumentService;
import com.hrms.db.entities.Document;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/documents")
public class DocumentController {

    private final DocumentService service;

    public DocumentController(DocumentService service) {
        this.service = service;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam String employeeId,
            @RequestParam String type,
            @RequestParam(required = false) String performedBy,
            @RequestParam(required = false) String requesterId
    ) {
        String performer = performedBy != null ? performedBy : requesterId;
        return ResponseEntity.ok(service.upload(file, employeeId, type, performer));
    }

    @GetMapping("/employee/{empId}")
    public ResponseEntity<List<DocumentResponse>> getByEmployee(@PathVariable String empId) {
        List<DocumentResponse> response = service.getMetadataByEmployeeId(empId).stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/all/{empId}")
    public ResponseEntity<List<DocumentResponse>> getAllForHR(@PathVariable String empId) {
        List<DocumentResponse> response = service.getAllMetadataForHR(empId).stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/audit")
    public ResponseEntity<List<AuditLogEntity>> getAuditLogs(
            @RequestParam String role,
            @RequestParam String requesterId
    ) {
        return ResponseEntity.ok(service.getLogs(role, requesterId));
    }

    @GetMapping("/expiry")
    public ResponseEntity<List<DocumentMetadata>> getExpiringDocuments(
            @RequestParam String role,
            @RequestParam String requesterId
    ) {
        return ResponseEntity.ok(service.getExpiringDocs(role, requesterId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Document> getById(@PathVariable String id) {
        Document doc = service.getById(id);
        if (doc == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(doc);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.ok("Deleted successfully");
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<byte[]> download(
            @PathVariable String id,
            @RequestParam String requesterId
    ) {
        try {
            String relativePath = service.resolveFilePath(id);
            if (relativePath == null) {
                return ResponseEntity.notFound().build();
            }

            String baseDir = System.getProperty("user.dir");
            if (baseDir.contains("target")) {
                baseDir = baseDir.substring(0, baseDir.indexOf("target"));
            }

            java.io.File file = new java.io.File(baseDir + "/" + relativePath);
            if (!file.exists()) {
                return ResponseEntity.notFound().build();
            }

            byte[] data = Files.readAllBytes(file.toPath());
            service.logDownload(id, requesterId);

            return ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename=\"" + file.getName() + "\"")
                    .body(data);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/search")
    public List<DocumentResponse> search(
            @RequestParam String keyword,
            @RequestParam String role,
            @RequestParam String requesterId
    ) {
        return service.search(keyword, role, requesterId).stream()
                .map(this::toResponse)
                .toList();
    }

    private DocumentResponse toResponse(DocumentMetadata meta) {
        return new DocumentResponse(
                meta.getId(),
                meta.getDocumentType(),
                meta.getFilePath(),
                meta.getEmployeeId(),
                meta.getName(),
                meta.getVersion()
        );
    }
}
