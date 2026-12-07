package com.driveeasy.crfms.module.user.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.Period;

@Entity
@Table(name = "customers")
@PrimaryKeyJoinColumn(name = "user_id")
public class Customer extends User {

    private String fullName;
    private String cnic;
    private String licenseNo;
    private LocalDate licenseExpiry;
    private LocalDate dateOfBirth;
    private String address;

    @Enumerated(EnumType.STRING)
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;

    private boolean isBlacklisted = false;
    private String blacklistReason;
    private String rejectionReason;
    private String cnicFrontUrl;
    private String cnicBackUrl;
    private String licenseImageUrl;

    public Customer() {
        this.role = Role.CUSTOMER;
    }

    public int getAge() {
        if (dateOfBirth == null) return 0;
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

    public boolean isAtLeast21() {
        return getAge() >= 21;
    }

    public boolean isLicenseValid(LocalDate checkDate) {
        return licenseExpiry != null && !licenseExpiry.isBefore(checkDate);
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getCnic() { return cnic; }
    public void setCnic(String cnic) { this.cnic = cnic; }
    public String getLicenseNo() { return licenseNo; }
    public void setLicenseNo(String licenseNo) { this.licenseNo = licenseNo; }
    public LocalDate getLicenseExpiry() { return licenseExpiry; }
    public void setLicenseExpiry(LocalDate licenseExpiry) { this.licenseExpiry = licenseExpiry; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public VerificationStatus getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(VerificationStatus verificationStatus) { this.verificationStatus = verificationStatus; }
    public boolean isBlacklisted() { return isBlacklisted; }
    public void setBlacklisted(boolean blacklisted) { isBlacklisted = blacklisted; }
    public String getBlacklistReason() { return blacklistReason; }
    public void setBlacklistReason(String blacklistReason) { this.blacklistReason = blacklistReason; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
    public String getCnicFrontUrl() { return cnicFrontUrl; }
    public void setCnicFrontUrl(String cnicFrontUrl) { this.cnicFrontUrl = cnicFrontUrl; }
    public String getCnicBackUrl() { return cnicBackUrl; }
    public void setCnicBackUrl(String cnicBackUrl) { this.cnicBackUrl = cnicBackUrl; }
    public String getLicenseImageUrl() { return licenseImageUrl; }
    public void setLicenseImageUrl(String licenseImageUrl) { this.licenseImageUrl = licenseImageUrl; }
}
