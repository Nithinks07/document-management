package com.project.documentmanagement.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "employees")   // ✅ matches DB team table
public class EmployeeEntity {

    @Id
    @Column(name = "emp_id")
    private String empId;

    @Column(name = "name")
    private String name;

    public String getEmpId() {
        return empId;
    }

    public void setEmpId(String empId) {
        this.empId = empId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}