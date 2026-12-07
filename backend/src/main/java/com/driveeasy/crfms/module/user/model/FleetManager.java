package com.driveeasy.crfms.module.user.model;

import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "fleet_managers")
@PrimaryKeyJoinColumn(name = "user_id")
public class FleetManager extends User {

    private String fullName;
    private String department;

    public FleetManager() {
        this.role = Role.FLEET_MANAGER;
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
}
