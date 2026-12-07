package com.driveeasy.crfms.module.payment.service;

import com.driveeasy.crfms.module.payment.model.RentalAgreement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * SRP: AgreementRepository extracted from RentalAgreement responsibilities.
 */
public interface AgreementRepository extends JpaRepository<RentalAgreement, Long> {
    Optional<RentalAgreement> findByBookingId(Long bookingId);
}
