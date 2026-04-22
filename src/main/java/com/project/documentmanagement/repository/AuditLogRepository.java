package com.project.documentmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import com.project.documentmanagement.entity.AuditLogEntity;

public interface AuditLogRepository extends JpaRepository<AuditLogEntity, Long> {

    List<AuditLogEntity> findByEmployeeId(String employeeId);
}