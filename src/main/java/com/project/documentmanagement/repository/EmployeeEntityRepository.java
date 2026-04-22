package com.project.documentmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.project.documentmanagement.entity.EmployeeEntity;

public interface EmployeeEntityRepository extends JpaRepository<EmployeeEntity, String> {
}