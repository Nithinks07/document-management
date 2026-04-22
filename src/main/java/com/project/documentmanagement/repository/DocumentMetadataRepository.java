package com.project.documentmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import com.project.documentmanagement.entity.DocumentMetadata;

public interface DocumentMetadataRepository extends JpaRepository<DocumentMetadata, String> {

    List<DocumentMetadata> findByEmployeeIdAndName(String employeeId, String name);

    DocumentMetadata findByFilePath(String filePath);

    List<DocumentMetadata> findByEmployeeId(String employeeId);

    List<DocumentMetadata> findByDocumentTypeContainingIgnoreCaseOrNameContainingIgnoreCase(
            String type,
            String name
    );

    List<DocumentMetadata> findByEmployeeIdAndDocumentTypeContainingIgnoreCaseOrEmployeeIdAndNameContainingIgnoreCase(
            String empId1,
            String type,
            String empId2,
            String name
    );

    List<DocumentMetadata> findByExpiryAtBetween(long start, long end);

    List<DocumentMetadata> findByEmployeeIdAndExpiryAtBetween(String employeeId, long start, long end);
}
