package com.driveeasy.crfms.module.payment.repository;

import com.driveeasy.crfms.module.payment.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Optional<Invoice> findByRentalId(Long rentalId);
}
