package com.driveeasy.crfms.module.user.model;

import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "branch_staff")
@PrimaryKeyJoinColumn(name = "user_id")
public class BranchStaff extends User {

    private String fullName;
    private Long branchId;
    private String employeeCode;

    public BranchStaff() {
        this.role = Role.BRANCH_STAFF;
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public Long getBranchId() { return branchId; }
    public void setBranchId(Long branchId) { this.branchId = branchId; }
    public String getEmployeeCode() { return employeeCode; }
    public void setEmployeeCode(String employeeCode) { this.employeeCode = employeeCode; }
}
