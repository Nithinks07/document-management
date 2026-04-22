package com.project.documentmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import com.hrms.db.entities.Document;

public interface DocumentRepository extends JpaRepository<Document, String> {

    List<Document> findByEmployeeEmpId(String empId);

    List<Document> findByEmployeeEmpIdAndDocumentType(String empId, String documentType);

    List<Document> findByVerificationStatus(String status);
   
List<Document> findByDocumentTypeContainingIgnoreCaseOrFilePathContainingIgnoreCase(
        String documentType,
        String filePath
);


}



