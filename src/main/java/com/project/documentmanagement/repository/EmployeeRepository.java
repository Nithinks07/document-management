package com.project.documentmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.hrms.db.entities.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, String> {
}