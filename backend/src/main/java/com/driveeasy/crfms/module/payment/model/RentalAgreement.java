package com.driveeasy.crfms.module.payment.model;

import jakarta.persistence.*;
import java.security.SecureRandom;
import java.time.LocalDateTime;

/**
 * Single Responsibility Principle (SRP):
 * RentalAgreement holds ONLY agreement state and OTP generation/verification logic.
 * Billing, PDF generation, persistence, and notifications live in separate classes.
 */
@Entity
@Table(name = "rental_agreements")
public class RentalAgreement {

    private static final SecureRandom RANDOM = new SecureRandom();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long agreementId;

    @Column(unique = true, nullable = false)
    private Long bookingId;

    @Column(columnDefinition = "TEXT")
    private String termsContent;

    private String otpCode;
    private LocalDateTime signedAt;
    private boolean isSigned = false;

    public RentalAgreement() {}

    public String generateOTP() {
        int code = 100000 + RANDOM.nextInt(900000);
        this.otpCode = String.valueOf(code);
        return this.otpCode;
    }

    public boolean verifyOTP(String inputOtp) {
        if (inputOtp != null && this.otpCode != null && this.otpCode.equals(inputOtp.trim())) {
            this.isSigned = true;
            this.signedAt = LocalDateTime.now();
            return true;
        }
        return false;
    }

    public Long getAgreementId() { return agreementId; }
    public void setAgreementId(Long agreementId) { this.agreementId = agreementId; }
    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
    public String getTermsContent() { return termsContent; }
    public void setTermsContent(String termsContent) { this.termsContent = termsContent; }
    public String getOtpCode() { return otpCode; }
    public void setOtpCode(String otpCode) { this.otpCode = otpCode; }
    public LocalDateTime getSignedAt() { return signedAt; }
    public void setSignedAt(LocalDateTime signedAt) { this.signedAt = signedAt; }
    public boolean isSigned() { return isSigned; }
    public void setSigned(boolean signed) { isSigned = signed; }
}
