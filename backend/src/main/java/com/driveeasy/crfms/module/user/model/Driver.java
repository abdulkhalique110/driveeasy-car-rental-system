package com.driveeasy.crfms.module.user.model;

import jakarta.persistence.*;

@Entity
@Table(name = "drivers")
@PrimaryKeyJoinColumn(name = "user_id")
public class Driver extends User {

    private String fullName;
    private String licenseNo;

    @Enumerated(EnumType.STRING)
    private DriverAvailability availability = DriverAvailability.AVAILABLE;

    private int tripCount = 0;

    public Driver() {
        this.role = Role.DRIVER;
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getLicenseNo() { return licenseNo; }
    public void setLicenseNo(String licenseNo) { this.licenseNo = licenseNo; }
    public DriverAvailability getAvailability() { return availability; }
    public void setAvailability(DriverAvailability availability) { this.availability = availability; }
    public int getTripCount() { return tripCount; }
    public void setTripCount(int tripCount) { this.tripCount = tripCount; }
}
